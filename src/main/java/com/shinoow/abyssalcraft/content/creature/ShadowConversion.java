package com.shinoow.abyssalcraft.content.creature;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyEntities;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyHostileMob;
import com.shinoow.abyssalcraft.core.world.ACDimensions;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** What dies in the Dark Realm, or by the hand of a shadow, can rise again as a shadow of its size. */
public final class ShadowConversion {

    private ShadowConversion() {}

    public static void onDeath(ServerLevel level, LivingEntity victim, Entity attacker) {
        if (CreatureKinds.isShadow(victim)) return;
        boolean amongShadows = level.dimension() == ACDimensions.DARK_REALM
            || attacker instanceof LivingEntity living && CreatureKinds.isShadow(living);
        if (!amongShadows || !(victim instanceof Player) && !level.random.nextBoolean()) return;
        LegacyHostileMob shadow = shadowFor(victim).create(level);
        if (shadow == null) return;
        shadow.moveTo(victim.getX(), victim.getY(), victim.getZ(), victim.getYRot(), victim.getXRot());
        if (victim.hasCustomName()) shadow.setCustomName(victim.getCustomName());
        shadow.setPersistenceRequired();
        level.addFreshEntity(shadow);
    }

    private static EntityType<? extends LegacyHostileMob> shadowFor(LivingEntity victim) {
        if (victim instanceof Player) return LegacyEntities.SHADOW_MONSTER.get();
        if (victim.getBbHeight() >= 2.2F) return LegacyEntities.SHADOW_BEAST.get();
        return victim.getBbHeight() >= 1.2F ? LegacyEntities.SHADOW_MONSTER.get() : LegacyEntities.SHADOW_CREATURE.get();
    }
}
