package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** An entity that is no creature, such as a portal or a black hole, with the hooks of {@link MonsterCompat}. */
public abstract class ACSimpleEntity extends Entity {

    protected ACSimpleEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Registers the synced fields. Runs while the entity is being constructed. */
    protected void defineSyncedData(SyncedData data) {}

    protected void saveData(DataWriter out) {}

    protected void loadData(DataReader in) {}

    //? if <1.21 {
    @Override
    protected final void defineSynchedData() {
        defineSyncedData(entityData::define);
    }
    //?} else {
    /*@Override
    protected final void defineSynchedData(SynchedEntityData.Builder builder) {
        defineSyncedData(builder::define);
    }
    *///?}

    @Override
    protected final void addAdditionalSaveData(CompoundTag tag) {
        saveData(DataCompat.writer(tag, level().registryAccess()));
    }

    @Override
    protected final void readAdditionalSaveData(CompoundTag tag) {
        loadData(DataCompat.reader(tag, level().registryAccess()));
    }
}
