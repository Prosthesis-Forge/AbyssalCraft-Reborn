package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

//? if <1.21 {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobType;
//?} else {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
*///?}

/** A monster with one set of hooks for the methods whose form depends on the Minecraft version. */
public abstract class MonsterCompat extends Monster {

    protected MonsterCompat(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    /** Registers the synced fields. Runs while the entity is being constructed. */
    protected void defineSyncedData(SyncedData data) {}

    protected void saveData(DataWriter out) {}

    protected void loadData(DataReader in) {}

    /** Runs once when the monster enters the world for the first time. */
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {}

    /** The loot table under {@code entities/} to use in place of the one of the type, or {@code null}. */
    protected String lootTable() {
        return null;
    }

    //? if <1.21 {
    @Override
    protected final void defineSynchedData() {
        super.defineSynchedData();
        defineSyncedData(entityData::define);
    }

    @Override
    public final SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                              MobSpawnType reason, SpawnGroupData group, CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group, tag);
        onSpawn(level, difficulty);
        return result;
    }

    @Override
    protected final ResourceLocation getDefaultLootTable() {
        String table = lootTable();
        return table == null ? super.getDefaultLootTable() : ACRef.id("entities/" + table);
    }

    @Override
    public final MobType getMobType() {
        return CreatureTraits.mobType(this, super.getMobType());
    }

    @Override
    public final boolean canBreatheUnderwater() {
        return getType().is(CreatureTraits.CAN_BREATHE_UNDER_WATER);
    }
    //?} else {
    /*@Override
    protected final void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        defineSyncedData(builder::define);
    }

    @Override
    public final SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                              MobSpawnType reason, SpawnGroupData group) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
        onSpawn(level, difficulty);
        return result;
    }

    @Override
    protected final ResourceKey<LootTable> getDefaultLootTable() {
        String table = lootTable();
        return table == null ? super.getDefaultLootTable()
            : ResourceKey.create(Registries.LOOT_TABLE, ACRef.id("entities/" + table));
    }
    *///?}

    @Override
    public final void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        saveData(DataCompat.writer(tag, level().registryAccess()));
    }

    @Override
    public final void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        loadData(DataCompat.reader(tag, level().registryAccess()));
    }
}
