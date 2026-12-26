package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.CoralGrowth;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * What Asorah does in the air. She circles, falls upon somebody along a line or lets her breath run over the ground, and
 * after every attack she flies low for a while. After two of them she stays above her foes to blow them away with her
 * wings, and is out of breath so low that a sword reaches her, or later in the fight she comes down for good.
 */
final class DragonFlying {

    static final String DIVE = "attack.dive";
    static final String STRAFE = "attack.strafe";
    static final String GUST = "attack.gust";
    static final String LAND = "attack.land";

    /** So many attacks follow each other before she comes within reach. */
    private static final int PATIENCE = 2;
    private static final int PAUSE = 90;
    private static final int LATER_PAUSE = 60;
    private static final double HIGH = 13.0D;
    /** How high she rises when she leaves the ground, and stands in the air when she has no way to fly. */
    static final double RISEN = 9.0D;
    private static final double LOW = 6.5D;
    private static final double LOW_CIRCLE = 14.0D;
    private static final double FARTHEST = 44.0D;
    /** After so many ticks without anybody to fight she goes home. */
    private static final int CALM = 100;
    /** So long she looks for a place to land before she attacks from the air again. */
    private static final int SEARCH = 60;

    /** The tick of each move from which on the marks on the ground show where it strikes. */
    private static final int DIVE_MARKED = 12;
    private static final int STRAFE_MARKED = 14;
    private static final int GUST_MARKED = 8;
    private static final int LAND_MARKED = 12;

    private static final int DIVE_WINDUP = 30;
    /** The ticks from the beginning of the fall until her claws are over the mark, and as many up again. */
    private static final int FALL = 13;
    private static final double DIVE_SPEED = 1.25D;
    /** She loses speed after the lowest point. */
    private static final double DIVE_BRAKE = 0.029D;
    private static final double DIVE_HIGH = 11.0D;
    private static final double DIVE_LOW = 2.3D;
    private static final double DIVE_OUT = 6.0D;
    private static final double CLAWS = 2.8D;
    private static final int CLAW_TICKS = 6;

    static final int STRAFE_WINDUP = 36;
    static final int STRAFE_TICKS = 44;
    private static final double STRAFE_SPEED = 0.55D;
    private static final double STRIP = 12.0D;
    private static final double STRIP_WIDTH = 2.4D;
    private static final double STRAFE_HEIGHT = 6.5D;
    /** Where her breath meets the ground in low flight, measured from her middle. */
    private static final double SPOUT = 11.7D;

    private static final int GUST_WINDUP = 24;
    private static final int FIRST_BEAT = 3;
    private static final int SECOND_BEAT = 13;
    private static final int GUST_TICKS = 16;
    private static final double GUST_RADIUS = 9.0D;
    private static final double GUST_HEIGHT = 6.8D;
    private static final double GUST_DISTANCE = 7.0D;
    private static final double PANTING_HEIGHT = 3.0D;

    private static final int LAND_WINDUP = 26;
    private static final int DROP = 6;
    private static final double DROP_HEIGHT = 11.0D;
    private static final double LAND_RADIUS = 6.0D;

    private final DragonBoss dragon;
    private final DragonFlightController flight;
    private final Omens omens;

    /** Where the present attack strikes, and the direction in which she flies over it. */
    private Vec3 mark = Vec3.ZERO;
    private Vec3 line = new Vec3(0.0D, 0.0D, 1.0D);
    private final Set<LivingEntity> struck = new HashSet<>();
    private int attacks;
    private int alone;
    private int searching;

    DragonFlying(DragonBoss dragon, DragonFlightController flight, Omens omens) {
        this.dragon = dragon;
        this.flight = flight;
        this.omens = omens;
    }

    void learn(Moves moves) {
        moves.add(DIVE).lasts(DIVE_WINDUP, FALL * 2, 24).reach(4.0D, FARTHEST).turning(0.0F, 0.0F)
            .when(target -> mayAttack(target) && attacks < PATIENCE)
            .onStart(this::aim).windingUp(this::aimDive).acting(this::dive).onEnd(this::end);
        moves.add(STRAFE).lasts(STRAFE_WINDUP, STRAFE_TICKS, 20).reach(4.0D, FARTHEST).turning(0.0F, 0.0F)
            .when(target -> mayAttack(target) && attacks < PATIENCE)
            .onStart(this::aim).windingUp(this::aimStrafe).acting(this::strafe).onEnd(this::end);
        moves.add(GUST).lasts(GUST_WINDUP, GUST_TICKS, 44).reach(0.0D, FARTHEST).turning(0.0F, 0.0F)
            .when(target -> mayAttack(target) && (attacks >= PATIENCE) == (dragon.phase() == 1))
            .onStart(this::aimBeside).windingUp(this::aimGust).acting(this::gust).onEnd(() -> {
                end();
                if (dragon.phase() == 1) attacks = 0;
            });
        moves.add(LAND).lasts(LAND_WINDUP, DROP, 34).reach(0.0D, FARTHEST).turning(0.0F, 0.0F)
            .when(target -> mayAttack(target) && dragon.phase() > 1 && attacks >= PATIENCE && flight.isOpen(under(target)))
            .onStart(this::aim).windingUp(this::aimLanding)
            .acting(tick -> {
                if (tick == DROP - 1) land();
            })
            .onEnd(this::end);
    }

    private boolean mayAttack(LivingEntity target) {
        return !dragon.isGrounded() && dragon.isRested() && flight.guards(target);
    }

    private void end() {
        omens.discard();
        struck.clear();
        attacks++;
        dragon.tire(dragon.phase() == 1 ? PAUSE : LATER_PAUSE);
    }

    /** She has just left the ground. */
    void begin() {
        attacks = 0;
        alone = 0;
        dragon.tire(PAUSE / 2);
    }

    /** For how many ticks she breathes at a time of the low flight, or -1 if she does not. */
    static float breath(float time) {
        return time < STRAFE_WINDUP || time >= STRAFE_WINDUP + STRAFE_TICKS ? -1.0F : time - STRAFE_WINDUP;
    }

    private static Vec3 under(LivingEntity target) {
        return Reach.onGround(target.level(), target.position());
    }

    /** Aims at where the target is now. */
    private void aim() {
        LivingEntity target = dragon.getTarget();
        if (target != null && target.isAlive()) mark = under(target);
        else if (mark == Vec3.ZERO) mark = Reach.before(dragon, FARTHEST / 2.0D);
        Vec3 way = mark.subtract(dragon.position()).multiply(1.0D, 0.0D, 1.0D);
        if (way.length() > 4.0D) line = way.normalize();
    }

    /** Aims at a place before the target, so that it is not right under her and sees her wings. */
    private void aimBeside() {
        if (dragon.getTarget() == null && mark != Vec3.ZERO) return;
        aim();
        mark = Reach.onGround(dragon.level(), mark.subtract(line.scale(GUST_DISTANCE)));
    }

    // ---------------------------------------------------------------- the ways

    /** Flies on without a move. */
    void cruise() {
        LivingEntity target = dragon.getTarget();
        if (target == null) {
            if (++alone < CALM) flight.circle(flight.home(), LOW_CIRCLE, LOW);
            else if (flight.alight()) dragon.settle();
            return;
        }
        alone = 0;
        Vec3 middle = flight.leashed(target.position());
        flight.survey(middle);
        if (!dragon.isRested()) {
            searching = 0;
            flight.circle(middle, LOW_CIRCLE, LOW);
            return;
        }
        flight.circle(middle, DragonFlightController.WIDE, HIGH);
        if (attacks >= PATIENCE && ++searching > SEARCH) attacks = 0;
    }

    /** Flies as the current move wants, so that she is where she has to be at the given tick of it. */
    void fly(int tick) {
        Moves moves = dragon.moves();
        if (moves.is(DIVE)) flyDive(tick);
        else if (moves.is(STRAFE)) flyStrafe(tick);
        else if (moves.is(GUST)) flyGust(tick);
        else if (moves.is(LAND)) flyLanding(tick);
        else flight.hover(RISEN, dragon.getTarget() == null ? null : dragon.getTarget().position(), 4.0F);
    }

    private void circleLow() {
        flight.circle(flight.leashed(mark), LOW_CIRCLE, LOW);
    }

    private void flyDive(int tick) {
        if (tick <= DIVE_WINDUP + FALL * 2) flight.face(dragon.position().add(line), 7.0F);
        if (tick <= DIVE_WINDUP) flight.approach(falling(-FALL), line.scale(DIVE_SPEED), DIVE_WINDUP + 1 - tick);
        else if (tick <= DIVE_WINDUP + FALL * 2) flight.follow(falling(tick - DIVE_WINDUP - FALL));
        else circleLow();
    }

    /** Where she is so many ticks after the lowest point of the dive, or before it. */
    private Vec3 falling(int tick) {
        double way = DIVE_SPEED * tick - (tick > 0 ? DIVE_BRAKE * tick * tick : 0.0D);
        double height = Mth.lerp((1.0D - Math.cos(Math.PI * tick / FALL)) / 2.0D, DIVE_LOW, tick < 0 ? DIVE_HIGH : DIVE_OUT);
        return mark.add(line.scale(way)).add(0.0D, height, 0.0D);
    }

    private void flyStrafe(int tick) {
        int time = tick - STRAFE_WINDUP;
        if (time > STRAFE_TICKS) {
            circleLow();
            return;
        }
        flight.face(dragon.position().add(line), 7.0F);
        Vec3 place = mark.add(line.scale(Math.max(time, 0) * STRAFE_SPEED - STRIP - SPOUT));
        double ground = Math.max(mark.y, flight.floor(place.x, place.z));
        if (time <= 0) flight.approach(new Vec3(place.x, ground + STRAFE_HEIGHT, place.z), line.scale(STRAFE_SPEED), 1 - time);
        else flight.follow(new Vec3(place.x, Mth.lerp(0.2D, dragon.getY(), ground + STRAFE_HEIGHT), place.z));
    }

    private void flyGust(int tick) {
        if (tick <= GUST_WINDUP + GUST_TICKS) {
            flight.face(mark.add(line.scale(GUST_DISTANCE)), 6.0F);
            flight.approach(mark.add(0.0D, GUST_HEIGHT, 0.0D), Vec3.ZERO, GUST_WINDUP + 1 - tick);
        } else {
            LivingEntity target = dragon.getTarget();
            flight.hover(PANTING_HEIGHT, target == null ? null : target.position(), 1.5F);
        }
    }

    private void flyLanding(int tick) {
        double height = Mth.clamp((double) (tick - LAND_WINDUP) / DROP, 0.0D, 1.0D);
        Vec3 place = mark.add(0.0D, DROP_HEIGHT * (1.0D - height * height), 0.0D);
        if (tick <= LAND_WINDUP) {
            flight.face(dragon.position().add(line), 6.0F);
            flight.approach(place, Vec3.ZERO, LAND_WINDUP + 1 - tick);
        } else {
            flight.touchDown(place);
        }
    }

    // ---------------------------------------------------------------- the blows

    private void aimDive(int tick) {
        if (tick <= DIVE_MARKED) aim();
        if (tick == 8) Blows.sound(dragon, "entity.ender_dragon.growl", 6.0F, 0.75F);
        if (tick != DIVE_MARKED) return;
        for (int index = -2; index <= 2; index++) {
            Vec3 place = Reach.onGround(dragon.level(), mark.add(line.scale(index * 4.0D)));
            omens.add(place, 3.0D, DIVE_WINDUP - DIVE_MARKED + FALL + (int) Math.round(index * 4.0D / DIVE_SPEED));
        }
    }

    private void dive(int tick) {
        int time = tick - FALL;
        if (tick == 0) Blows.sound(dragon, "entity.phantom.swoop", 6.0F, 0.4F);
        if (Math.abs(time) > CLAW_TICKS) return;
        Vec3 claws = Reach.onGround(dragon.level(), new Vec3(dragon.getX() + line.x, mark.y, dragon.getZ() + line.z));
        Blows.crumbs(dragon, claws, 12);
        if (time == 0) {
            Blows.sound(dragon, "entity.ravager.attack", 5.0F, 0.6F);
            Blows.sound(dragon, "entity.generic.explode", 2.0F, 0.8F);
        }
        for (LivingEntity victim : Reach.near(dragon, claws, CLAWS)) {
            if (!struck.add(victim) || !dragon.strike(victim, 1.2F)) continue;
            Body.knock(victim, dragon.position().subtract(line.scale(4.0D)), 1.0D, 0.6D);
        }
    }

    private void aimStrafe(int tick) {
        if (tick <= STRAFE_MARKED) aim();
        if (tick == 14) Blows.sound(dragon, "entity.warden.sonic_charge", 6.0F, 0.7F);
        if (tick != STRAFE_MARKED) return;
        for (double way = STRIP_WIDTH - STRIP; way < STRIP; way += STRIP_WIDTH * 2.0D) {
            omens.add(Reach.onGround(dragon.level(), mark.add(line.scale(way))), STRIP_WIDTH,
                STRAFE_WINDUP - STRAFE_MARKED + (int) ((way + STRIP) / STRAFE_SPEED));
        }
    }

    private void strafe(int tick) {
        if (tick == 0) Blows.sound(dragon, "entity.ender_dragon.shoot", 6.0F, 0.5F);
        if (tick % 6 == 0) Blows.sound(dragon, "block.fire.ambient", 5.0F, 0.6F);
        Vec3 place = mark.add(line.scale(tick * STRAFE_SPEED - STRIP));
        if (tick % 3 == 0) dragon.scorch(Reach.onGround(dragon.level(), place), STRIP_WIDTH + 0.4D, struck);
        if (tick % 9 == 4) CoralGrowth.pour(dragon, place);
    }

    private void aimGust(int tick) {
        if (tick <= GUST_MARKED) aimBeside();
        if (tick == GUST_MARKED) omens.add(mark, GUST_RADIUS, GUST_WINDUP - GUST_MARKED + FIRST_BEAT);
        if (tick == 14) Blows.sound(dragon, "entity.ender_dragon.growl", 6.0F, 1.0F);
    }

    private void gust(int tick) {
        if (tick != FIRST_BEAT && tick != SECOND_BEAT) return;
        Blows.sound(dragon, "entity.ender_dragon.flap", 8.0F, 0.4F);
        for (double ring = 3.0D; ring < GUST_RADIUS; ring += 2.5D) Blows.crack(dragon, mark, ring);
        for (LivingEntity victim : Reach.near(dragon, mark, GUST_RADIUS)) {
            if (dragon.strike(victim, 0.5F)) Body.knock(victim, mark, 1.6D, 0.5D);
        }
        if (tick == FIRST_BEAT) omens.add(mark, GUST_RADIUS, SECOND_BEAT - FIRST_BEAT);
    }

    private void aimLanding(int tick) {
        if (tick <= LAND_MARKED) {
            Vec3 last = mark;
            aim();
            if (tick > 0 && !flight.isOpen(mark)) mark = last;
        }
        if (tick == 6) Blows.sound(dragon, "entity.ender_dragon.growl", 6.0F, 0.6F);
        if (tick == LAND_MARKED) omens.add(mark, LAND_RADIUS, LAND_WINDUP + DROP - LAND_MARKED);
    }

    private void land() {
        dragon.crash(mark, LAND_RADIUS);
        for (LivingEntity victim : Reach.near(dragon, mark, LAND_RADIUS)) {
            if (dragon.strike(victim, 1.2F)) Body.knock(victim, mark, 1.1D, 0.5D);
        }
        dragon.settle();
    }
}
