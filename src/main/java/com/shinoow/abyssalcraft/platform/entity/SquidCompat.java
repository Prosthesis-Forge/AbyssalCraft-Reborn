package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.level.Level;

//? if >=1.21 {
/*import net.minecraft.network.syncher.SynchedEntityData;
*///?}

/** A squid whose synced fields are registered alike on all versions. */
public abstract class SquidCompat extends Squid {

    protected SquidCompat(EntityType<? extends Squid> type, Level level) {
        super(type, level);
    }

    /** Registers the synced fields. Runs while the entity is being constructed. */
    protected void defineSyncedData(SyncedData data) {}

    //? if <1.21 {
    @Override
    protected final void defineSynchedData() {
        super.defineSynchedData();
        defineSyncedData(entityData::define);
    }
    //?} else {
    /*@Override
    protected final void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        defineSyncedData(builder::define);
    }
    *///?}
}
