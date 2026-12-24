package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/** Keeps a whole creature as data, to bring it back later. */
public final class EntityDataCompat {

    private EntityDataCompat() {}

    /** All data of the creature together with its type. */
    public static CompoundTag save(Entity entity) {
        CompoundTag data = entity.saveWithoutId(new CompoundTag());
        data.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        return data;
    }

    /** The creature {@link #save} saved, not yet in the level, or {@code null} if its type is gone. */
    public static Entity create(CompoundTag data, ServerLevel level) {
        return EntityType.create(data.copy(), level).orElse(null);
    }
}
