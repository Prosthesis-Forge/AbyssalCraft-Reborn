package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

//? if <1.21 {
import net.minecraft.nbt.CompoundTag;
//?}
//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
*///?}

/** A zombie with some hooks of {@link MonsterCompat}. */
public abstract class ZombieCompat extends Zombie implements StrikingMob {

    protected ZombieCompat(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    /** Whether the zombie may pick up the item, if it picks up any at all. */
    protected boolean mayPickUp(ItemStack stack) {
        return true;
    }

    /** Runs once when the zombie enters the world for the first time. */
    protected abstract void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty);

    //? if >=26.1 {
    /*@Override
    public final boolean wantsToPickUp(ServerLevel level, ItemStack stack) {
        return mayPickUp(stack) && super.wantsToPickUp(level, stack);
    }
    *///?} else {
    @Override
    public final boolean wantsToPickUp(ItemStack stack) {
        return mayPickUp(stack) && super.wantsToPickUp(stack);
    }
    //?}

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
