package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** A zombie with the spawn hook of {@link MonsterCompat}. */
public abstract class ZombieCompat extends Zombie {

    protected ZombieCompat(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    /** Runs once when the zombie enters the world for the first time. */
    protected abstract void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty);

    //? if <1.21 {
    @Override
    public final SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                              MobSpawnType reason, SpawnGroupData group, CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group, tag);
        onSpawn(level, difficulty);
        return result;
    }
    //?} else {
    /*@Override
    public final SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                              MobSpawnType reason, SpawnGroupData group) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
        onSpawn(level, difficulty);
        return result;
    }
    *///?}
}
