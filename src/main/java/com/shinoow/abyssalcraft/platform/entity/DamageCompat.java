package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
*///?}

/** Damage whose outcome matters. Where it does not, {@code Entity.hurt} is the same on all versions. */
public final class DamageCompat {

    private DamageCompat() {}

    /** Returns whether the victim took damage. Always false on the client. */
    public static boolean hurt(Entity victim, DamageSource source, float amount) {
        //? if >=26.1 {
        /*return victim.level() instanceof ServerLevel level && victim.hurtServer(level, source, amount);
        *///?} else {
        return !victim.level().isClientSide() && victim.hurt(source, amount);
        //?}
    }

    /** Lets the creature strike as in melee and returns whether that hurt the victim. */
    public static boolean strike(Mob attacker, Entity victim) {
        //? if >=26.1 {
        /*return attacker.level() instanceof ServerLevel level && attacker.doHurtTarget(level, victim);
        *///?} else {
        return attacker.doHurtTarget(victim);
        //?}
    }

    /** Kills the entity at once, whatever protects it. */
    public static void kill(Entity victim) {
        //? if >=26.1 {
        /*if (victim.level() instanceof ServerLevel level) victim.kill(level);
        *///?} else {
        victim.kill();
        //?}
    }
}
