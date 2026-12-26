package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * The moves of a lesser dreadbeast. It charges straight ahead until a wall stuns it, and leaps so that the ground
 * breaks. The sacs on its back give birth to dread spawn until somebody breaks them from behind or from above.
 */
final class DreadBeast {

    static final int ALL_SACS = 3;
    private static final String CHARGE = "attack.charge";
    private static final double CHARGE_SPEED = 0.62D;
    private static final double LEAP = 0.55D;
    private static final double SMASH_RADIUS = 3.0D;
    /** A weaker blow breaks no sac. */
    private static final float BREAKING_BLOW = 3.0F;
    /** From how many degrees on somebody stands behind the beast. */
    private static final double BACK = 100.0D;

    private final DreadSpawn creature;
    private final Set<LivingEntity> trampled = new HashSet<>();
    private Vec3 way = Vec3.ZERO;
    private Vec3 landing = Vec3.ZERO;
    private Omen omen;
    private boolean smashed;

    DreadBeast(DreadSpawn creature) {
        this.creature = creature;
        creature.moves().add("attack.swipe").lasts(12, 2, 14).reach(1.8D).turning(15.0F, 0.0F)
            .hits(() -> {
                Blows.sound(creature, "entity.player.attack.sweep", 1.2F, 0.5F);
                Blows.sound(creature, "entity.ravager.attack", 1.0F, 0.7F);
                Blows.strikeAll(creature, Reach.ahead(creature, 2.4D, 140.0D), 1.0F);
            });
        creature.moves().add(CHARGE).lasts(24, 24, 20).cooldown(160).reach(4.0D, 14.0D).turning(12.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(creature, "entity.ravager.roar", 1.5F, 0.6F);
                if (tick % 6 == 5) scrape();
            })
            .acting(this::charge)
            .onEnd(trampled::clear);
        creature.moves().add("attack.pounce").lasts(18, Body.flight(LEAP), 22).cooldown(140).reach(3.0D, 9.0D).turning(12.0F, 0.0F)
            .windingUp(this::crouch)
            .acting(this::pounce)
            .onEnd(() -> {
                if (omen != null) omen.discard();
                omen = null;
            });
        // Whoever stays out of the reach of its feet gets something else.
        creature.moves().add("attack.spit").lasts(20, 3, 14).cooldown(40).reach(0.0D, 24.0D).turning(12.0F, 3.0F).when(this::isOutOfReach)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(creature, "entity.slime.squish", 1.5F, 0.4F);
            })
            .acting(tick -> creature.spit(1.5D, (tick - 1) * 6.0F));
        creature.moves().add(DreadSpawn.BIRTH).lasts(30, 0, 10).onCommand().windingUp(tick -> {
            if (tick == 2) Blows.sound(creature, "entity.slime.squish", 1.5F, 0.4F);
            if (tick == 29) creature.giveBirth();
        });
        creature.moves().add(DreadSpawn.STUNNED).lasts(50, 0, 0).onCommand();
        if (!creature.level().isClientSide()) creature.setSacs(ALL_SACS);
    }

    private boolean isOutOfReach(LivingEntity target) {
        return Reach.gap(creature, target) > 14.0D || target.getY() > creature.getY() + 4.0D || !target.onGround();
    }

    boolean isCharging() {
        return creature.moves().is(CHARGE);
    }

    /** Paws the ground before it runs. */
    private void scrape() {
        Blows.sound(creature, "entity.hoglin.step", 1.2F, 0.5F);
        Blows.crumbs(creature, creature.position().add(Body.facing(creature).scale(0.9D)), 10);
    }

    private void charge(int tick) {
        if (tick == 0) way = Body.facing(creature);
        if (tick % 4 == 0) {
            Blows.sound(creature, "entity.ravager.step", 1.5F, 0.6F);
            Blows.crumbs(creature, creature.position(), 6);
        }
        for (LivingEntity victim : Reach.around(creature, 0.4D)) {
            if (trampled.add(victim) && Blows.strike(creature, victim, 1.2F)) Body.knock(victim, creature.position(), 1.2D, 0.4D);
        }
        double up = creature.getDeltaMovement().y;
        if (tick > 0 && creature.horizontalCollision && creature.onGround()) {
            boolean step = creature.level().noCollision(creature, creature.getBoundingBox().move(way.x * 0.6D, 1.05D, way.z * 0.6D));
            if (!step) {
                crash();
                return;
            }
            up = 0.42D;
        }
        creature.setDeltaMovement(way.x * CHARGE_SPEED, up, way.z * CHARGE_SPEED);
    }

    private void crash() {
        Blows.sound(creature, "entity.generic.explode", 0.7F, 1.2F);
        Blows.sound(creature, "entity.ravager.stunned", 1.5F, 0.6F);
        Blows.crack(creature, creature.position().add(way), 1.2D);
        creature.shred(creature.position().add(way.x, 1.0D, way.z), 20, 0.5D);
        creature.moves().start(DreadSpawn.STUNNED);
    }

    private void crouch(int tick) {
        LivingEntity target = creature.getTarget();
        if (tick == 2) Blows.sound(creature, "entity.hoglin.angry", 1.5F, 0.5F);
        if (tick < 6 || target == null) return;
        landing = Reach.onGround(creature.level(), target.position());
        if (tick == 6) omen = Omen.mark((ServerLevel) creature.level(), landing, SMASH_RADIUS, 12 + Body.flight(LEAP), DreadFlesh.SIGN);
        else if (omen != null) omen.setPos(landing);
    }

    private void pounce(int tick) {
        if (tick == 0) {
            smashed = false;
            Blows.sound(creature, "entity.ravager.attack", 1.5F, 0.5F);
            Body.leap(creature, landing, LEAP, 1.3D);
        }
        if (smashed || !(creature.onGround() && tick > 3) && tick < Body.flight(LEAP) - 1) return;
        smashed = true;
        creature.setDeltaMovement(0.0D, creature.getDeltaMovement().y, 0.0D);
        Vec3 place = creature.position();
        Blows.sound(creature, "entity.generic.explode", 1.0F, 0.9F);
        Blows.crack(creature, place, SMASH_RADIUS);
        for (LivingEntity victim : Reach.near(creature, place, SMASH_RADIUS)) {
            if (Blows.strike(creature, victim, 1.1F)) Body.knock(victim, place, 0.6D, 0.5D);
        }
    }

    /** The beast has lost health. */
    void hurt(DamageSource source, float amount) {
        Vec3 origin = Reach.origin(source);
        if (amount < BREAKING_BLOW || creature.sacs() == 0 || origin == null) return;
        boolean above = origin.y > creature.getY() + creature.getBbHeight() * 0.75D;
        if (!above && !Reach.isBehind(creature, origin, BACK)) return;
        creature.setSacs(creature.sacs() - 1);
        if (creature.moves().is(DreadSpawn.BIRTH)) creature.moves().stop();
        Vec3 back = creature.position().add(Body.facing(creature).scale(-0.4D)).add(0.0D, creature.getBbHeight(), 0.0D);
        Blows.sound(creature, "entity.slime.death", 1.5F, 0.7F);
        Blows.sound(creature, "entity.turtle.egg_crack", 1.5F, 0.5F);
        Blows.shards(creature, "minecraft:orange_stained_glass", back, 16, 0.3D);
        creature.shred(back, 24, 0.4D);
    }
}
