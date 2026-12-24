package com.shinoow.abyssalcraft.content.world;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;

import com.shinoow.abyssalcraft.content.creature.boss.JzaharBoss;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;

/** The rules of J'zahar's realm. */
public final class Omothol {

    private Omothol() {}

    /** Lets whatever falls between the islands land in the Dark Realm. Returns whether it has left. */
    public static boolean fall(Entity entity) {
        if (entity.level().dimension() != ACDimensions.OMOTHOL || entity instanceof Projectile) return false;
        Entity fallen = DimensionTeleport.teleport(entity, ACDimensions.DARK_REALM);
        if (fallen == null) return false;
        fallen.resetFallDistance();
        if (fallen instanceof ServerPlayer player) {
            player.addEffect(MobEffectCompat.vanillaEffect(MobEffects.DAMAGE_RESISTANCE, 80, 255));
            player.addEffect(MobEffectCompat.vanillaEffect(MobEffects.BLINDNESS, 20, 0));
        }
        return true;
    }

    /** Whether the realm keeps this creature from teleporting. It then pays for the attempt. */
    public static boolean holds(LivingEntity creature, float damage) {
        if (creature.level().dimension() != ACDimensions.OMOTHOL || creature instanceof JzaharBoss) return false;
        if (damage > 0.0F) creature.hurt(creature.damageSources().fall(), damage);
        creature.addEffect(MobEffectCompat.vanillaEffect(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
        creature.addEffect(MobEffectCompat.vanillaEffect(MobEffects.WEAKNESS, 200, 1));
        return true;
    }
}
