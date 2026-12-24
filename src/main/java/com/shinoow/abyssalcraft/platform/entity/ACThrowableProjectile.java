package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** A thrown projectile without synchronised data of its own. It is gone once it has hit something. */
public abstract class ACThrowableProjectile extends ThrowableProjectile {

    protected ACThrowableProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    /** Whether the projectile flies through an entity as if it were not there. */
    protected boolean spares(Entity target) {
        return false;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        Entity whole = EntityPartCompat.whole(target);
        return super.canHitEntity(target) && !hasPassenger(whole) && !spares(whole);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) discard();
    }

    //? if forge {
    @Override
    protected void defineSynchedData() {}
    //?} else {
    /*@Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}
    *///?}
}
