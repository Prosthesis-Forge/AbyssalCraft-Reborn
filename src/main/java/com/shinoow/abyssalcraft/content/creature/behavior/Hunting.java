package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.function.Predicate;

/**
 * Whom the creatures of the mod attack besides players. The prey of a creature is the entity type tag
 * {@code abyssalcraft:prey/<creature>}, so data packs can give every creature its enemies.
 */
public final class Hunting {

    private Hunting() {}

    /** Shows a creature its prey when it enters a world. */
    public static void begin(Entity entity) {
        ResourceLocation id = EntityType.getKey(entity.getType());
        if (!(entity instanceof Mob hunter) || !id.getNamespace().equals(ModInfo.MOD_ID)) return;
        TagKey<EntityType<?>> prey = CreatureKinds.tag("prey/" + id.getPath());
        if (!RegistryCompat.members(BuiltInRegistries.ENTITY_TYPE, prey).isEmpty()) hunt(hunter, 10, other -> EntityTypeCompat.is(other.getType(), prey));
    }

    /** Lets a creature attack what it sees of its prey, when no player is in sight. It looks around once in so many ticks. */
    public static void hunt(Mob hunter, int interval, Predicate<LivingEntity> prey) {
        hunter.targetSelector.addGoal(3, EntityCompat.attackAny(hunter, interval, prey));
    }
}
