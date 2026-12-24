package com.shinoow.abyssalcraft.content.creature.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.platform.entity.ACThrowableProjectile;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.content.plague.ACEffects;

/** The ink of the coralium squid. */
public class InkProjectile extends ACThrowableProjectile {

    public InkProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity living) {
            boolean immune = EffectHooks.isCoraliumImmune(living);
            if (!immune && random.nextBoolean()) {
                living.addEffect(MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, 100, 0));
            }
            if (!immune && random.nextInt(4) == 0) living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100));
            if (!immune && random.nextInt(5) == 0) living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
            if (!immune) {
                living.hurt(damageSources().thrown(this, getOwner()), 2.0F);
            }
        }
    }
}
