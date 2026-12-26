package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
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
import net.minecraft.world.phys.HitResult;

/** The ink of the coralium squid. It bursts into a cloud that blinds everybody in it. */
public class InkProjectile extends ACThrowableProjectile {

    private static final double CLOUD = 1.8D;
    private static final int BLIND_TICKS = 60;

    public InkProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void trail(double x, double y, double z) {
        level().addParticle(ParticleTypes.SPLASH, x, y, z, 0.0D, 0.0D, 0.0D);
        level().addParticle(ParticleTypes.SQUID_INK, x, y, z, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void onHit(HitResult result) {
        if (!level().isClientSide()) burst();
        super.onHit(result);
    }

    private void burst() {
        Blows.sound(this, "entity.squid.squirt", 1.0F, 0.8F);
        Blows.cloud(this, ParticleTypes.SQUID_INK, position(), 40, CLOUD / 3.0D, 0.03D);
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(CLOUD))) {
            if (victim != getOwner() && !EffectHooks.isCoraliumImmune(victim)) {
                victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_TICKS));
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(result.getEntity() instanceof LivingEntity living) || EffectHooks.isCoraliumImmune(living)) return;
        if (random.nextBoolean()) Infection.coralium(living);
        if (random.nextInt(5) == 0) living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
        living.hurt(damageSources().thrown(this, getOwner()), 2.0F);
    }
}
