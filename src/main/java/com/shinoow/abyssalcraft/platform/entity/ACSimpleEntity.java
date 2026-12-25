package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

//? if >=1.21 {
/*import net.minecraft.network.syncher.SynchedEntityData;
*///?}
//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}

/** An entity that is no creature and cannot be hurt. */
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

    //? if >=26.1 {
    /*@Override
    public final boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected final void addAdditionalSaveData(ValueOutput output) {
        saveData(DataCompat.writer(output));
    }

    @Override
    protected final void readAdditionalSaveData(ValueInput input) {
        loadData(DataCompat.reader(input));
    }
    *///?} else {
    @Override
    public final boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected final void addAdditionalSaveData(CompoundTag tag) {
        saveData(DataCompat.writer(tag, level().registryAccess()));
    }

    @Override
    protected final void readAdditionalSaveData(CompoundTag tag) {
        loadData(DataCompat.reader(tag, level().registryAccess()));
    }
    //?}
}
