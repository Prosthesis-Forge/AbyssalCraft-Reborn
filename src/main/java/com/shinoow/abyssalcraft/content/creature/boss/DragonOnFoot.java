package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.CoralGrowth;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What Asorah does on the ground: claws in quick succession, a bite for those who keep away from them, the tail for
 * those behind her, and her breath in a fan. In the second phase she takes off again after a while. In the last one she
 * cannot, so she leaps, and calls crystals out of the ground.
 */
final class DragonOnFoot {

    static final String RIGHT_CLAW = "attack.claw_right";
    static final String LEFT_CLAW = "attack.claw_left";
    static final String BITE = "attack.bite";
    static final String SLAM = "attack.slam";
    static final String TAIL = "attack.tail";
    static final String BREATH = "attack.breath";
    static final String LEAP = "attack.leap";
    static final String CRYSTALS = "attack.crystals";
    static final String TAKEOFF = "misc.takeoff";

    private static final int PAUSE = 40;
    private static final int LAST_PAUSE = 25;
    /** How long she stays on the ground in the second phase, at least and at most. */
    private static final int STAY = 300;
    private static final int LONGEST_STAY = 400;
    private static final double TOO_FAR = 26.0D;
    /** She goes on with a series of blows while the target is no farther away. */
    private static final double STILL_CLOSE = 7.5D;

    private static final double CLAW_REACH = 4.5D;
    private static final double JAWS_AHEAD = 9.5D;
    private static final double JAWS = 3.0D;
    private static final double SLAM_AHEAD = 7.5D;
    private static final double SLAM_RADIUS = 5.0D;

    private static final double TAIL_REACH = 9.0D;
    private static final int TAIL_TICKS = 8;
    private static final int TAIL_COOLDOWN = 90;

    static final int BREATH_WINDUP = 26;
    private static final int BREATH_MARKED = 10;
    static final int BREATH_TICKS = 32;
    /** How far to the right the fan of her breath begins, as in the animation. It ends as far on the left. */
    private static final float FAN = 42.0F;
    private static final double SPOUT = 13.5D;
    /** Whoever stands under her neck is safe from her breath. */
    private static final double UNDER_NECK = 7.0D;
    private static final double BREATH_END = 19.0D;
    private static final float BREATH_WIDTH = 9.0F;

    private static final int LEAP_WINDUP = 16;
    private static final int LEAP_MARKED = 8;
    private static final int LEAP_TICKS = 16;
    private static final double LEAP_HEIGHT = 6.0D;
    private static final double LEAP_RADIUS = 5.5D;

    private static final int CRYSTALS_WINDUP = 24;
    private static final int CRYSTALS_MARKED = 6;

    private final DragonBoss dragon;
    private final DragonFlightController flight;
    private final Omens omens;
    private final Set<LivingEntity> struck = new HashSet<>();
    /** The move that follows the present one, in a series of blows. */
    @Nullable
    private String next;
    private int leavesAt;
    private int sweepsAt;
    private Vec3 from = Vec3.ZERO;
    private Vec3 mark = Vec3.ZERO;
    /** The crystals come in lines and in rings by turns. */
    private boolean rings;

    DragonOnFoot(DragonBoss dragon, DragonFlightController flight, Omens omens) {
        this.dragon = dragon;
        this.flight = flight;
        this.omens = omens;
    }

    void learn(Moves moves) {
        light(moves, RIGHT_CLAW).lasts(11, 3, 8).reach(0.0D, CLAW_REACH).hits(() -> {
            swipe();
            follow(LEFT_CLAW, 1.0F);
        });
        light(moves, LEFT_CLAW).lasts(9, 3, 8).reach(0.0D, CLAW_REACH).onCommand().hits(() -> {
            swipe();
            follow(dragon.isRested() ? SLAM : BITE, dragon.phase() == 3 ? 0.8F : 0.5F);
        });
        light(moves, BITE).lasts(10, 3, 11).reach(2.5D, 8.0D).hits(() -> {
            bite();
            if (dragon.phase() == 3) follow(RIGHT_CLAW, 0.6F);
        });
        heavy(moves, SLAM).lasts(16, 3, 28).cooldown(120).reach(0.0D, 7.0D).weight(6).turning(5.0F, 0.0F)
            .windingUp(this::raiseHands).hits(this::slam);
        moves.add(TAIL).lasts(16, TAIL_TICKS, 20).turning(0.0F, 0.0F).onCommand()
            .onStart(dragon::settle).windingUp(this::coil).acting(this::sweepTail).onEnd(this::end);
        heavy(moves, BREATH).lasts(BREATH_WINDUP, BREATH_TICKS, 28).cooldown(180).reach(4.0D, 14.0D).weight(14).turning(0.0F, 0.0F)
            .windingUp(this::aimBreath).acting(this::breathe);
        moves.add(TAKEOFF).lasts(14, 10, 8).turning(0.0F, 0.0F).onCommand().windingUp(tick -> {
            if (tick == 6) Blows.sound(dragon, "entity.ender_dragon.growl", 5.0F, 0.9F);
        }).acting(tick -> {
            if (tick == 0) takeOff();
        });
        heavy(moves, LEAP).lasts(LEAP_WINDUP, LEAP_TICKS, 26).cooldown(90).reach(8.0D, 30.0D).weight(12).turning(6.0F, 0.0F)
            .when(target -> isReady(target) && dragon.phase() == 3 && flight.isOpen(landing(target)))
            .windingUp(this::aimLeap).acting(tick -> {
                if (tick == LEAP_TICKS - 1) land();
            });
        heavy(moves, CRYSTALS).lasts(CRYSTALS_WINDUP, 6, 36).cooldown(150).reach(0.0D, 24.0D).weight(12).turning(4.0F, 0.0F)
            .throughWalls().when(target -> isReady(target) && dragon.phase() == 3)
            .windingUp(this::callCrystals).hits(this::strikeGround);
    }

    /** For how many ticks she breathes at a time of the move, or -1 if she does not. */
    static float breath(float time) {
        return time < BREATH_WINDUP || time >= BREATH_WINDUP + BREATH_TICKS ? -1.0F : time - BREATH_WINDUP;
    }

    private Move light(Moves moves, String name) {
        return moves.add(name).turning(7.0F, 1.0F).when(target -> stands() && !flight.isBehind(target)).onStart(dragon::settle)
            .windingUp(tick -> {
                if (tick == 1) Blows.sound(dragon, "entity.ravager.attack", 3.0F, 0.6F);
            });
    }

    private Move heavy(Moves moves, String name) {
        return moves.add(name).when(this::isReady).onStart(dragon::settle).onEnd(this::end);
    }

    private boolean stands() {
        return dragon.isGrounded() && next == null;
    }

    private boolean isReady(LivingEntity target) {
        return stands() && dragon.isRested() && !flight.isBehind(target);
    }

    private void end() {
        omens.discard();
        struck.clear();
        dragon.tire(dragon.phase() == 3 ? LAST_PAUSE : PAUSE);
    }

    /** Goes on with another blow if the target is still close, with a certain chance. */
    private void follow(String move, float chance) {
        LivingEntity target = dragon.getTarget();
        if (target != null && Reach.gap(dragon, target) < STILL_CLOSE && dragon.getRandom().nextFloat() < chance) next = move;
    }

    // ---------------------------------------------------------------- the ways

    /** She has come down, or a blow has thrown her down. */
    void begin() {
        next = null;
        leavesAt = dragon.phase() == 2 ? dragon.tickCount + Mth.nextInt(dragon.getRandom(), STAY, LONGEST_STAY) : 0;
    }

    /** What she does between two moves. */
    void wander() {
        LivingEntity target = dragon.getTarget();
        boolean flies = dragon.phase() < 3 && !flight.isUnderLowRoof();
        flight.survey(dragon.position());
        if (target == null) {
            next = null;
            if (flight.fromHome() < 5.0D) flight.walk(null);
            else if (flies) dragon.moves().start(TAKEOFF);
            else flight.walk(flight.home());
            return;
        }
        if (next != null) {
            String move = next;
            next = null;
            dragon.moves().start(move);
        } else if (dragon.tickCount >= sweepsAt && isAnybodyBehind()) {
            sweepsAt = dragon.tickCount + TAIL_COOLDOWN;
            dragon.moves().start(TAIL);
        } else if (flies && (dragon.tickCount >= leavesAt || Reach.gap(dragon, target) > TOO_FAR)) {
            dragon.moves().start(TAKEOFF);
        } else {
            flight.walk(Reach.gap(dragon, target) > 2.0D ? flight.leashed(target.position()) : target.position());
        }
        shove();
    }

    /** Moves as the current move wants, so that she is where she has to be at the given tick of it. */
    void step(int tick) {
        Moves moves = dragon.moves();
        if (moves.is(LEAP) && tick > LEAP_WINDUP && tick <= LEAP_WINDUP + LEAP_TICKS) leap(tick - LEAP_WINDUP);
        else flight.walk(null);
    }

    private void takeOff() {
        Blows.sound(dragon, "entity.ender_dragon.flap", 8.0F, 0.5F);
        Blows.crack(dragon, dragon.position(), 5.0D);
        dragon.rise();
    }

    /** Nobody stands within her body. */
    private void shove() {
        if (dragon.tickCount % 4 != 0) return;
        for (LivingEntity other : Reach.around(dragon, 0.0D)) {
            if (other.getBoundingBox().intersects(dragon.trunk())) Body.knock(other, dragon.position(), 0.5D, 0.15D);
        }
    }

    private boolean isAnybodyBehind() {
        if (dragon.tickCount % 5 != 0) return false;
        for (LivingEntity other : Reach.around(dragon, TAIL_REACH - 2.0D)) {
            if ((other instanceof Player || other == dragon.getTarget()) && flight.isBehind(other)) return true;
        }
        return false;
    }

    /** How far somebody is to the right of where she faces, seen from her middle, in degrees from -180 to 180. */
    private float aside(LivingEntity other) {
        Vec3 way = other.position().subtract(dragon.position());
        return Mth.wrapDegrees((float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F - dragon.getYRot());
    }

    private Vec3 place(double degrees, double distance) {
        Vec3 way = Vec3.directionFromRotation(0.0F, dragon.getYRot() + (float) degrees).scale(distance);
        return Reach.onGround(dragon.level(), dragon.position().add(way));
    }

    // ---------------------------------------------------------------- the blows

    private void swipe() {
        Blows.sound(dragon, "entity.player.attack.sweep", 3.0F, 0.5F);
        for (LivingEntity victim : Reach.ahead(dragon, CLAW_REACH, 140.0D)) {
            if (dragon.strike(victim, 0.8F)) Body.knock(victim, dragon.position(), 0.5D, 0.2D);
        }
    }

    private void bite() {
        Blows.sound(dragon, "entity.phantom.bite", 4.0F, 0.4F);
        for (LivingEntity victim : Reach.near(dragon, Reach.before(dragon, JAWS_AHEAD), JAWS)) dragon.strike(victim, 1.0F);
    }

    private void raiseHands(int tick) {
        if (tick == 0) {
            Blows.sound(dragon, "entity.ender_dragon.growl", 4.0F, 0.8F);
            omens.add(Reach.before(dragon, SLAM_AHEAD), SLAM_RADIUS, 16);
        }
        omens.move(0, Reach.before(dragon, SLAM_AHEAD));
    }

    private void slam() {
        Vec3 place = Reach.before(dragon, SLAM_AHEAD);
        dragon.crash(place, SLAM_RADIUS);
        for (LivingEntity victim : Reach.near(dragon, place, SLAM_RADIUS)) {
            if (dragon.strike(victim, 1.4F)) Body.knock(victim, dragon.position(), 0.9D, 0.6D);
        }
    }

    private void coil(int tick) {
        if (tick != 0) return;
        Blows.sound(dragon, "entity.ender_dragon.ambient", 4.0F, 0.7F);
        for (int side = -1; side <= 1; side++) omens.add(place(180.0D + side * 62.0D, 8.0D), 4.0D, 16 + 4 + side * 3);
    }

    /** The tail goes from her left flank around behind her to the right one. */
    private void sweepTail(int tick) {
        if (tick == 0) Blows.sound(dragon, "entity.player.attack.sweep", 5.0F, 0.35F);
        float reached = 80.0F + 200.0F * (tick + 1) / TAIL_TICKS;
        for (LivingEntity victim : Reach.around(dragon, TAIL_REACH)) {
            // Counted from her front to the left, up to a full circle.
            float angle = Mth.positiveModulo(-aside(victim), 360.0F);
            if (angle < 80.0F || angle > Math.min(reached, 280.0F) || !struck.add(victim)) continue;
            if (dragon.strike(victim, 1.0F)) Body.knock(victim, dragon.position(), 1.3D, 0.45D);
        }
    }

    private void aimBreath(int tick) {
        LivingEntity target = dragon.getTarget();
        if (tick < BREATH_MARKED && target != null) flight.face(target.position(), 6.0F);
        if (tick == 6) Blows.sound(dragon, "entity.warden.sonic_charge", 5.0F, 0.8F);
        if (tick != BREATH_MARKED) return;
        for (float angle = FAN; angle >= -FAN; angle -= FAN / 3.0F) {
            omens.add(place(angle, SPOUT), 3.0D, BREATH_WINDUP - BREATH_MARKED + passes(angle));
        }
    }

    /** The tick of the breath in which it goes over a direction. */
    private static int passes(float angle) {
        return Math.round((FAN - angle) / (FAN * 2.0F) * (BREATH_TICKS - 2)) + 1;
    }

    private void breathe(int tick) {
        if (tick == 0) Blows.sound(dragon, "entity.ender_dragon.shoot", 6.0F, 0.5F);
        if (tick % 6 == 0) Blows.sound(dragon, "block.fire.ambient", 5.0F, 0.6F);
        float angle = FAN - FAN * 2.0F * (tick - 1) / (BREATH_TICKS - 2);
        if (tick % 8 == 4) CoralGrowth.pour(dragon, place(angle, SPOUT));
        for (LivingEntity victim : Reach.ahead(dragon, BREATH_END, 180.0D)) {
            double distance = victim.position().subtract(dragon.position()).horizontalDistance();
            if (distance > UNDER_NECK && distance < BREATH_END && Math.abs(aside(victim) - angle) < BREATH_WIDTH
                && dragon.getSensing().hasLineOfSight(victim)) dragon.scorch(victim, struck);
        }
    }

    // ---------------------------------------------------------------- the last phase

    private Vec3 landing(LivingEntity target) {
        return Reach.onGround(dragon.level(), flight.leashed(target.position()));
    }

    private void aimLeap(int tick) {
        LivingEntity target = dragon.getTarget();
        if (tick == 0) {
            mark = Reach.before(dragon, 12.0D);
            Blows.sound(dragon, "entity.ravager.roar", 4.0F, 0.7F);
        }
        if (tick <= LEAP_MARKED && target != null && (tick == 0 || flight.isOpen(landing(target)))) mark = landing(target);
        if (tick == LEAP_MARKED) omens.add(mark, LEAP_RADIUS, LEAP_WINDUP - LEAP_MARKED + LEAP_TICKS);
        from = dragon.position();
    }

    private void leap(int tick) {
        if (tick == 1) Blows.sound(dragon, "entity.ender_dragon.flap", 6.0F, 0.6F);
        double way = (double) tick / LEAP_TICKS;
        flight.touchDown(from.lerp(mark, way).add(0.0D, LEAP_HEIGHT * 4.0D * way * (1.0D - way), 0.0D));
    }

    private void land() {
        dragon.crash(mark, LEAP_RADIUS);
        for (LivingEntity victim : Reach.near(dragon, mark, LEAP_RADIUS)) {
            if (dragon.strike(victim, 1.2F)) Body.knock(victim, mark, 1.0D, 0.5D);
        }
    }

    /** The signs of the crystals show for a while before she strikes the ground, and then one after the other bursts. */
    private void callCrystals(int tick) {
        if (tick == 2) Blows.sound(dragon, "entity.ender_dragon.growl", 5.0F, 0.6F);
        if (tick != CRYSTALS_MARKED) return;
        LivingEntity target = dragon.getTarget();
        double ahead = target == null ? 0.0D : aside(target);
        int first = CRYSTALS_WINDUP - CRYSTALS_MARKED;
        if (rings) {
            for (int index = 0; index < 11; index++) grow(ahead + index * 360.0D / 11.0D, 8.5D, first);
            for (int index = 0; index < 16; index++) grow(ahead + index * 360.0D / 16.0D, 14.0D, first + 14);
        } else {
            for (double side : List.of(-30.0D, 0.0D, 30.0D)) {
                for (int index = 0; index < 8; index++) grow(ahead + side, 6.5D + index * 2.8D, first + index * 3);
            }
        }
        rings = !rings;
    }

    private void grow(double degrees, double distance, int ticks) {
        CoralGrowth.burst(dragon, place(degrees, distance), ticks);
    }

    private void strikeGround() {
        dragon.crash(Reach.before(dragon, SLAM_AHEAD), 3.0D);
        for (LivingEntity victim : Reach.near(dragon, Reach.before(dragon, SLAM_AHEAD), 3.0D)) dragon.strike(victim, 1.0F);
    }
}
