package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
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

    /** Whether a raised shield stops the damage. */
    public static boolean isBlocked(LivingEntity victim, DamageSource source) {
        //? if >=26.1 {
        /*Vec3 origin = source.getSourcePosition();
        return origin != null && victim.isBlocking() && !source.is(DamageTypeTags.BYPASSES_SHIELD)
            && origin.subtract(victim.position()).dot(Vec3.directionFromRotation(0.0F, victim.getYHeadRot())) > 0.0D;
        *///?} else {
        return victim.isDamageSourceBlocked(source);
        //?}
    }

    /** Keeps a player from raising the shield again for five seconds, as an axe does. */
    public static void disableShield(LivingEntity victim) {
        if (!(victim instanceof Player player)) return;
        //? if >=26.1 {
        /*ItemStack shield = player.getItemBlockingWith();
        if (shield != null && player.level() instanceof ServerLevel level) {
            shield.get(DataComponents.BLOCKS_ATTACKS).disable(level, player, 5.0F, shield);
        }
        *///?} else if >=1.21 {
        /*player.disableShield();
        *///?} else {
        player.disableShield(true);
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

    /** The ticks for which the last blow protects the victim. As long as there are more than 10, only a harder blow hurts it. */
    public static int cooldown(Entity victim) {
        //? if >=26.4 {
        /*return victim instanceof LivingEntity living ? living.damageCooldownTime : 0;
        *///?} else {
        return victim.invulnerableTime;
        //?}
    }

    /** Lets the next blow hurt the victim, however soon it comes. */
    public static void endCooldown(Entity victim) {
        //? if >=26.4 {
        /*if (victim instanceof LivingEntity living) living.damageCooldownTime = 0;
        *///?} else {
        victim.invulnerableTime = 0;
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
