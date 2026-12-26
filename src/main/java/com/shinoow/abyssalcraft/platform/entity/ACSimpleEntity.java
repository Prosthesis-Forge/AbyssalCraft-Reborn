package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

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

/** An entity that is no creature. Unless it says otherwise nothing can hurt it. */
public abstract class ACSimpleEntity extends Entity {

    protected ACSimpleEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Registers the synced fields. Runs while the entity is being constructed. */
    protected void defineSyncedData(SyncedData data) {}

    protected void saveData(DataWriter out) {}

    protected void loadData(DataReader in) {}

    /** Somebody has hit it, which only happens if it is pickable. Runs on the server. Returns whether that hurt anybody. */
    protected boolean takeHit(DamageSource source, float amount) {
        return false;
    }

    /** The space that its picture takes up, if that is more than its box. */
    public AABB drawnBox() {
        return getBoundingBox();
    }

    //? if <26.1 {
    /** What is in view when any part of it is: the game does not draw an entity whose box it does not see. */
    @Override
    public final AABB getBoundingBoxForCulling() {
        return drawnBox();
    }
    //?}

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
        return takeHit(source, amount);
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
        return !level().isClientSide() && takeHit(source, amount);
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
