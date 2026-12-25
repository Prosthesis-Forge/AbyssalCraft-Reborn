package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.api.ACPluginRegistry;
import com.shinoow.abyssalcraft.api.ACPluginRegistry.Role;
import com.shinoow.abyssalcraft.content.creature.boss.ACBossMob;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;

import java.util.Set;

/**
 * What kinds of creature a living thing counts as, wherever a rule treats that kind differently. The kinds are entity
 * type tags. The configuration and plugins may add carriers of the plagues.
 */
public final class CreatureKinds {

    /** The beings of the Dark Realm. */
    public static final TagKey<EntityType<?>> SHADOW = tag("shadow_creatures");
    /** Shoggoths and the beings of Omothol. */
    public static final TagKey<EntityType<?>> OMOTHOL = tag("omothol_dwellers");
    public static final TagKey<EntityType<?>> CORALIUM_CARRIERS = tag("coralium_plague_carriers");
    public static final TagKey<EntityType<?>> DREAD_CARRIERS = tag("dread_plague_carriers");

    private CreatureKinds() {}

    public static boolean is(LivingEntity entity, TagKey<EntityType<?>> kind) {
        if (EntityTypeCompat.is(entity.getType(), kind)) return true;
        if (kind != CORALIUM_CARRIERS && kind != DREAD_CARRIERS) return false;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        boolean coralium = kind == CORALIUM_CARRIERS;
        Set<ResourceLocation> configured = coralium ? ComplexConfig.coraliumCarriers() : ComplexConfig.dreadCarriers();
        return configured.contains(id)
            || ACPluginRegistry.has(coralium ? Role.CORALIUM_PLAGUE_CARRIER : Role.DREAD_PLAGUE_CARRIER, entity.getType());
    }

    /** The creatures that most magic of the mod cannot hurt. */
    public static boolean isEldritch(LivingEntity entity) {
        return is(entity, OMOTHOL) || isShadow(entity);
    }

    public static boolean isShadow(LivingEntity entity) {
        return is(entity, SHADOW);
    }

    /** Creatures too powerful to be caged, drained, or brought back from the dead. */
    public static boolean isBoss(LivingEntity entity) {
        return entity instanceof ACBossMob || entity instanceof EliteMob
            || entity instanceof EnderDragon || entity instanceof WitherBoss;
    }

    public static TagKey<EntityType<?>> tag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, ACRef.id(path));
    }
}
