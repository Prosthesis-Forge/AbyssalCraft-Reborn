package com.shinoow.abyssalcraft.content.creature.projectile;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.ACThrowableProjectile;

/** A slug of dread that wounds and infects. It flies through those whom the dread plague cannot harm. */
public class DreadSlug extends ACThrowableProjectile {

    public DreadSlug(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean spares(Entity target) {
        return target instanceof LivingEntity living && EffectHooks.isDreadImmune(living);
    }

    /** It must first leave the body of its owner. */
    @Override
    protected void onHit(HitResult result) {
        if (tickCount > 5) super.onHit(result);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide() && result.getEntity() instanceof LivingEntity victim) {
            Infection.dread(victim);
            victim.hurt(damageSources().thrown(this, getOwner()), 6.0F);
        }
    }
}
