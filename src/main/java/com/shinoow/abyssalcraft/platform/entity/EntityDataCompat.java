package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

//? if >=26.1 {
/*import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
*///?}

//? if >=26.4 {
/*import net.minecraft.world.entity.EntitySpawnRequest;
*///?}

/** Whole creatures as data, and the data that this mod keeps with creatures of any mod. */
public final class EntityDataCompat {

    private EntityDataCompat() {}

    /** All data of the creature together with its type. */
    public static CompoundTag save(Entity entity) {
        //? if >=26.1 {
        /*TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        CompoundTag data = output.buildResult();
        *///?} else {
        CompoundTag data = entity.saveWithoutId(new CompoundTag());
        //?}
        data.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        return data;
    }

    /** Gives the entity the data that {@link #save} saved from another one of its type. */
    public static void load(Entity entity, CompoundTag data) {
        //? if >=26.1 {
        /*entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), data));
        *///?} else {
        entity.load(data);
        //?}
    }

    /** The creature {@link #save} saved, not yet in the level, or {@code null} if its type is gone. */
    public static Entity create(CompoundTag data, ServerLevel level) {
        //? if >=26.1 {
        /*return EntityType.create(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data), level,
            /^? if >=26.4 {^//^new EntitySpawnRequest(EntitySpawnReason.LOAD, true)^//^?} else {^/EntitySpawnReason.LOAD/^?}^/).orElse(null);
        *///?} else {
        return EntityType.create(data.copy(), level).orElse(null);
        //?}
    }

    /** A number that this mod keeps with an entity, 0 if there is none. */
    public static int count(Entity entity, String key) {
        return DataCompat.read(entity.getPersistentData(), null).getInt(key);
    }

    public static void setCount(Entity entity, String key, int count) {
        entity.getPersistentData().putInt(key, count);
    }
}
