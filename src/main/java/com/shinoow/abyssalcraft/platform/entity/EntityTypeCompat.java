package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}

/** Registers kinds of entities. */
public final class EntityTypeCompat {

    private EntityTypeCompat() {}

    public static <T extends Entity> Supplier<EntityType<T>> register(ModRegistrar<EntityType<?>> registrar, String id,
                                                                      EntityType.Builder<T> builder) {
        //? if >=26.1 {
        /*return registrar.register(id, () -> builder.build(ResourceKey.create(Registries.ENTITY_TYPE, ACRef.id(id))));
        *///?} else {
        return registrar.register(id, () -> builder.build(id));
        //?}
    }

    /** Whether the type has the tag. */
    public static boolean is(EntityType<?> type, TagKey<EntityType<?>> tag) {
        return type.builtInRegistryHolder().is(tag);
    }

    /** A monster, which leaves a peaceful world. */
    public static <T extends Mob> EntityType.Builder<T> monster(EntityType.EntityFactory<T> factory, float width, float height) {
        EntityType.Builder<T> builder = EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height);
        //? if >=26.1 {
        /*return builder.notInPeaceful();
        *///?} else {
        return builder;
        //?}
    }
}
