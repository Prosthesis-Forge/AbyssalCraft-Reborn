package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;

/** A thrown projectile without synchronised data of its own. */
public abstract class ACThrowableProjectile extends ThrowableProjectile {

    protected ACThrowableProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    //? if forge {
    @Override
    protected void defineSynchedData() {}
    //?} else {
    /*@Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}
    *///?}
}
