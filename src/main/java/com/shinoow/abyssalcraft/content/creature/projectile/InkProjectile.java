package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.ACThrowableProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** The ink of the coralium squid. */
public class InkProjectile extends ACThrowableProjectile {

    public InkProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void trail(double x, double y, double z) {
        level().addParticle(ParticleTypes.SPLASH, x, y, z, 0.0D, 0.0D, 0.0D);
        level().addParticle(ParticleTypes.SQUID_INK, x, y, z, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(result.getEntity() instanceof LivingEntity living) || EffectHooks.isCoraliumImmune(living)) return;
        if (random.nextBoolean()) Infection.coralium(living);
        if (random.nextInt(4) == 0) living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100));
        if (random.nextInt(5) == 0) living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
        living.hurt(damageSources().thrown(this, getOwner()), 2.0F);
    }
}
