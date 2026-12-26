package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Grip;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.creature.projectile.GateShard;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * What J'zahar does with his staff in the first phase, with the pages of his book in the second and with his true body in
 * the third. His spells are in {@link JzaharSpells}.
 */
final class JzaharFight {

    static final String STUNNED = "misc.stunned";
    private static final String BACKSWEEP = "attack.backsweep";
    private static final String OVERHEAD = "attack.overhead";
    private static final String LASH_LEFT = "attack.lash_left";
    private static final String SLAM = "attack.slam";
    private static final String HOLD = "misc.hold";

    /** The tick of the second phase in which he lets go of the staff, and that of the third in which his robe tears. */
    static final int LETTING_GO = 18;
    static final int TEARING = 28;

    private static final double STAFF_REACH = 3.4D;
    private static final double OVERHEAD_AHEAD = 3.5D;
    private static final double OVERHEAD_RADIUS = 2.6D;

    /** The line of force: circles in a row, one of which bursts every other tick. */
    private static final int STAB = 22;
    private static final int STAB_LOCKED = 8;
    private static final int LINE = 7;
    private static final double LINE_BEGIN = 2.6D;
    private static final double LINE_STEP = 1.8D;
    private static final double LINE_RADIUS = 1.2D;

    private static final float SHARD = 0.3F;

    private static final double SLAM_AHEAD = 4.0D;
    private static final double SLAM_RADIUS = 3.0D;
    private static final int LOCKED = 11;

    private static final int CROUCHING = 14;
    /** The speed with which he leaps up. */
    private static final double LEAP = 0.88D;
    private static final double LANDING_RADIUS = 3.2D;

    private static final double GRASP_RADIUS = 1.7D;
    private static final double GRASP_REACH = 7.0D;
    /** He cannot hold anybody who is wider than this. */
    private static final double LARGEST = 1.2D;
    private static final int HELD = 50;
    /** So much damage to him frees whom he holds. */
    private static final float LOOSENING = 25.0F;
    /** Where he holds them, seen from his feet. */
    private static final double EYE_AHEAD = 3.7D;
    private static final double EYE_HEIGHT = 3.4D;

    private final JzaharBoss master;
    private final Moves moves;
    private final Omens omens;
    private final Grip grip;
    private Vec3 place = Vec3.ZERO;
    private boolean landed;

    JzaharFight(JzaharBoss master, Omens omens) {
        this.master = master;
        this.omens = omens;
        moves = master.moves();
        grip = new Grip(master, () -> master.position().add(Body.facing(master).scale(EYE_AHEAD)).add(0.0D, EYE_HEIGHT, 0.0D));
        addStaff();
        addGates();
        addTrueForm();
        addRest();
    }

    private Move heavy(String name) {
        return moves.add(name).turning(0.0F, 0.0F).onEnd(this::end);
    }

    private void end() {
        omens.discard();
        master.tire();
    }

    // The staff

    private void addStaff() {
        moves.add("attack.sweep").lasts(12, 6, 8).reach(2.8D).turning(15.0F, 0.0F).when(target -> master.phase() == 1)
            .acting(tick -> {
                if (tick == 0) swing(0.6F, 150.0D);
                if (tick == 5 && isWithin(4.0D)) moves.start(BACKSWEEP);
            });
        moves.add(BACKSWEEP).lasts(9, 6, 9).onCommand().turning(15.0F, 0.0F)
            .acting(tick -> {
                if (tick == 0) swing(0.6F, 150.0D);
                if (tick == 5 && isWithin(5.0D)) moves.start(OVERHEAD);
            });
        heavy(OVERHEAD).lasts(16, 2, 26).onCommand()
            .windingUp(tick -> {
                if (tick < 9) master.aim(12.0F);
                if (tick == 2) omens.add(Reach.before(master, OVERHEAD_AHEAD), OVERHEAD_RADIUS, 14);
                else if (tick < 10) omens.move(0, Reach.before(master, OVERHEAD_AHEAD));
            })
            .hits(() -> smash(Reach.before(master, OVERHEAD_AHEAD), OVERHEAD_RADIUS, 1.0F));
        heavy("attack.stab").lasts(STAB, LINE * 2, 24).cooldown(140).reach(3.0D, 13.0D)
            .when(target -> master.phase() == 1 && master.isRested())
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(master, "entity.evoker.cast_spell", 2.0F, 0.6F);
                if (tick < STAB_LOCKED) master.aim(18.0F);
                if (tick != STAB_LOCKED) return;
                for (int step = 0; step < LINE; step++) omens.add(onLine(step), LINE_RADIUS, STAB - STAB_LOCKED + step * 2);
            })
            .acting(this::burst);
        moves.add("attack.shard").lasts(16, 2, 14).cooldown(50).reach(2.5D, 24.0D).when(target -> master.phase() == 1)
            .windingUp(tick -> {
                if (tick == 16 - GateShard.OPENING) openGate(1.6D, 0.0D);
            });
    }

    private void swing(float share, double degrees) {
        Blows.sound(master, "entity.player.attack.sweep", 1.5F, 0.6F);
        Blows.sound(master, "item.trident.throw", 1.5F, 0.6F);
        for (LivingEntity victim : Reach.ahead(master, STAFF_REACH, degrees)) {
            if (Blows.strike(master, victim, share)) Body.knock(victim, master.position(), 0.3D, 0.1D);
        }
    }

    private boolean isWithin(double distance) {
        LivingEntity target = master.getTarget();
        return target != null && target.isAlive() && Reach.gap(master, target) <= distance;
    }

    private void smash(Vec3 middle, double radius, float share) {
        Blows.sound(master, "entity.generic.explode", 1.5F, 0.8F);
        Blows.sound(master, "item.trident.hit_ground", 2.0F, 0.5F);
        Blows.crack(master, middle, radius);
        for (LivingEntity victim : Reach.near(master, middle, radius)) {
            if (Blows.strike(master, victim, share)) Body.knock(victim, master.position(), 0.5D, 0.45D);
        }
    }

    private Vec3 onLine(int step) {
        return Reach.before(master, LINE_BEGIN + step * LINE_STEP);
    }

    private void burst(int tick) {
        if (tick == 0) Blows.sound(master, "item.trident.hit_ground", 2.0F, 0.5F);
        if (tick % 2 != 0) return;
        Vec3 middle = onLine(tick / 2);
        Blows.sound(master, "block.amethyst_cluster.break", 1.5F, 0.6F + tick * 0.04F);
        Blows.crack(master, middle, LINE_RADIUS * 0.7D);
        Blows.shards(master, "minecraft:amethyst_block", middle.add(0.0D, 0.6D, 0.0D), 14, 0.3D);
        for (LivingEntity victim : Reach.near(master, middle, LINE_RADIUS)) {
            if (Blows.strike(master, victim, 0.8F)) Body.knock(victim, middle, 0.2D, 0.6D);
        }
    }

    // The pages and the gates

    private void addGates() {
        moves.add("attack.pages").lasts(12, 2, 12).reach(2.0D).turning(15.0F, 0.0F).when(target -> master.phase() == 2)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(master, "item.book.page_turn", 2.0F, 0.6F);
            })
            .hits(() -> {
                Blows.sound(master, "item.book.page_turn", 2.0F, 1.2F);
                Blows.sound(master, "entity.player.attack.sweep", 1.5F, 1.2F);
                for (LivingEntity victim : Reach.around(master, 2.6D)) {
                    if (Blows.strike(master, victim, 0.5F)) Body.knock(victim, master.position(), 0.6D, 0.2D);
                }
            });
        // The three gates open one after the other.
        moves.add("attack.gates").lasts(18, 14, 16).cooldown(100).reach(2.0D, 24.0D).turning(15.0F, 10.0F)
            .when(target -> master.phase() > 1)
            .windingUp(tick -> {
                if (tick == 18 - GateShard.OPENING) openGate(2.0D, 0.0D);
                if (tick == 23 - GateShard.OPENING) openGate(-2.0D, 0.0D);
                if (tick == 28 - GateShard.OPENING) openGate(0.0D, 1.8D);
            });
    }

    /** Opens a small gate before him, so many blocks to his left and above the usual height, out of which a shard comes. */
    private void openGate(double left, double above) {
        LivingEntity target = master.getTarget();
        if (target == null) return;
        Vec3 ahead = Body.facing(master);
        Vec3 spot = master.position().add(ahead.scale(1.2D))
            .add(ahead.z * left, master.getBbHeight() * 0.6D + above, -ahead.x * left);
        if (!master.level().noCollision(AABB.ofSize(spot, 0.4D, 0.4D, 0.4D))) spot = master.getEyePosition();
        GateShard.open(master, spot, target, (float) master.getAttributeValue(Attributes.ATTACK_DAMAGE) * SHARD);
    }

    // The true form

    private void addTrueForm() {
        moves.add("attack.lash_right").lasts(10, 2, 10).reach(2.5D).turning(20.0F, 0.0F).when(target -> master.phase() == 3)
            .acting(tick -> {
                if (tick == 0) lash();
                if (tick == 1 && isWithin(4.5D) && master.getRandom().nextInt(3) > 0) moves.start(LASH_LEFT);
            });
        moves.add(LASH_LEFT).lasts(10, 2, 10).reach(2.5D).turning(20.0F, 0.0F).when(target -> master.phase() == 3)
            .acting(tick -> {
                if (tick == 0) lash();
                if (tick == 1 && isWithin(6.0D) && master.isRested() && master.getRandom().nextInt(2) == 0) moves.start(SLAM);
            });
        heavy(SLAM).lasts(18, 2, 24).cooldown(80).reach(1.0D, 5.0D).when(target -> master.phase() == 3 && master.isRested())
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(master, "entity.ravager.roar", 2.0F, 0.5F);
                if (tick < LOCKED) master.aim(14.0F);
                if (tick == 4) omens.add(Reach.before(master, SLAM_AHEAD), SLAM_RADIUS, 14);
                else if (tick <= LOCKED) omens.move(0, Reach.before(master, SLAM_AHEAD));
            })
            .hits(() -> smash(Reach.before(master, SLAM_AHEAD), SLAM_RADIUS, 1.0F));
        heavy("attack.pounce").lasts(CROUCHING, Body.flight(LEAP), 22).cooldown(160).reach(5.0D, 15.0D)
            .when(target -> master.phase() == 3 && master.isRested())
            .windingUp(this::crouch)
            .acting(this::pounce);
        heavy("attack.grab").lasts(16, 3, 15).cooldown(240).reach(1.0D, 6.0D)
            .when(target -> master.phase() == 3 && master.isRested())
            .windingUp(this::reachOut)
            .hits(this::grab);
        moves.add(HOLD).lasts(HELD, 2, 20).onCommand().turning(0.0F, 0.0F)
            .windingUp(tick -> {
                if (grip.victim() == null) moves.stop();
                else if (tick % 14 == 4) Blows.sound(master, "entity.warden.heartbeat", 3.0F, 0.8F);
            })
            .hits(this::hurl)
            .onEnd(() -> {
                grip.release();
                master.tire();
            });
    }

    private void lash() {
        Blows.sound(master, "entity.player.attack.sweep", 1.5F, 0.5F);
        Blows.sound(master, "entity.slime.squish", 1.5F, 0.5F);
        for (LivingEntity victim : Reach.ahead(master, 3.4D, 160.0D)) {
            if (Blows.strike(master, victim, 0.6F)) Body.knock(victim, master.position(), 0.4D, 0.1D);
        }
    }

    private void crouch(int tick) {
        LivingEntity target = master.getTarget();
        if (tick == 0) place = master.position();
        if (tick == 2) Blows.sound(master, "entity.ravager.attack", 2.0F, 0.4F);
        if (tick < LOCKED) master.aim(18.0F);
        if (target == null || tick < 3 || tick >= LOCKED) return;
        place = Reach.onGround(master.level(), target.position());
        if (tick == 3) omens.add(place, LANDING_RADIUS, CROUCHING - 3 + Body.flight(LEAP));
        else omens.move(0, place);
    }

    private void pounce(int tick) {
        if (tick == 0) {
            landed = false;
            Blows.sound(master, "entity.slime.squish", 2.0F, 0.4F);
            Body.leap(master, place, LEAP, 1.6D);
        }
        if (landed || !(master.onGround() && tick > 3) && tick < Body.flight(LEAP) - 1) return;
        landed = true;
        master.setDeltaMovement(0.0D, master.getDeltaMovement().y, 0.0D);
        smash(master.position(), LANDING_RADIUS, 1.0F);
    }

    /** The sign follows its victim, but not farther than his arms reach. */
    private void reachOut(int tick) {
        LivingEntity target = master.getTarget();
        if (tick == 0) place = Reach.before(master, GRASP_REACH / 2.0D);
        if (tick == 2) Blows.sound(master, "entity.elder_guardian.ambient", 2.0F, 0.5F);
        if (tick >= LOCKED || target == null) return;
        master.aim(20.0F);
        Vec3 way = target.position().subtract(master.position()).multiply(1.0D, 0.0D, 1.0D);
        if (way.length() > GRASP_REACH) way = way.normalize().scale(GRASP_REACH);
        place = Reach.onGround(master.level(), master.position().add(way));
        if (tick == 4) omens.add(place, GRASP_RADIUS, 12);
        else if (tick > 4) omens.move(0, place);
    }

    private void grab() {
        Blows.sound(master, "entity.slime.squish", 2.0F, 0.5F);
        List<LivingEntity> victims = Reach.near(master, place, GRASP_RADIUS);
        LivingEntity victim = victims.stream().min(Comparator.comparingDouble(foe -> foe.distanceToSqr(place))).orElse(null);
        if (victim == null || !Blows.strike(master, victim, 0.25F) || !victim.isAlive() || victim.getBbWidth() > LARGEST) return;
        victim.stopRiding();
        moves.start(HOLD);
        grip.seize(victim, HELD + 2, LOOSENING);
    }

    private void hurl() {
        LivingEntity victim = grip.victim();
        grip.release();
        if (victim == null) return;
        Blows.sound(master, "entity.ravager.attack", 2.0F, 0.5F);
        Blows.strike(master, victim, 0.6F);
        Body.knock(victim, master.position(), 1.4D, 0.5D);
    }

    // Everything else

    private void addRest() {
        moves.add(JzaharBoss.PHASE_TWO).lasts(30, 2, 22).onCommand().turning(6.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(master, "block.bell.resonate", 3.0F, 0.6F);
                if (tick == LETTING_GO) Blows.sound(master, "item.trident.return", 3.0F, 0.5F);
            })
            .hits(() -> {
                Blows.sound(master, "block.end_portal.spawn", 1.5F, 1.2F);
                throwBack();
            })
            .onEnd(master::tire);
        moves.add(JzaharBoss.PHASE_THREE).lasts(34, 2, 24).onCommand().turning(6.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(master, "entity.elder_guardian.curse", 3.0F, 0.5F);
                if (tick != TEARING) return;
                Blows.sound(master, "entity.ender_dragon.growl", 5.0F, 0.5F);
                Blows.shards(master, "minecraft:blue_wool", master.position().add(0.0D, 2.5D, 0.0D), 60, 1.0D);
            })
            .hits(this::throwBack)
            .onEnd(master::tire);
        moves.add(STUNNED).lasts(1, 0, 59).onCommand();
        moves.add(RestGoal.REST).lastsUntilStopped();
        moves.add(RestGoal.RISE).lasts(30, 0, 0).onCommand();
    }

    /** Pushes those away who stand too close when he changes, without hurting them. */
    private void throwBack() {
        Blows.crack(master, master.position(), 3.0D);
        for (LivingEntity foe : Reach.around(master, 4.0D)) Body.knock(foe, master.position(), 1.0D, 0.3D);
    }

    /** Runs in every tick on the server. */
    void tick() {
        grip.tick();
    }

    /** He has lost health. */
    void hurt(float amount) {
        if (grip.victim() == null) return;
        grip.hurt(amount);
        if (grip.victim() == null && moves.is(HOLD)) master.stagger();
    }
}
