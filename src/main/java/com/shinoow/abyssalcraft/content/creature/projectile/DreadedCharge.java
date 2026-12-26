package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The fireball of Cha'garoth: dread damage, a plague cloud and a blast that breaks no blocks. */
public class DreadedCharge extends AbstractHurtingProjectile {

    /** It flies no longer than this. */
    private static final int LONGEST_FLIGHT = 200;

    private int fuse = LONGEST_FLIGHT;

    public DreadedCharge(EntityType<? extends AbstractHurtingProjectile> type, Level level) {
        super(type, level);
    }

    /** Lets it burst after so many ticks, even in the air. */
    public void burstsAfter(int ticks) {
        fuse = Math.min(ticks, LONGEST_FLIGHT);
    }

    /** The air does not slow it down. */
    @Override
    public void tick() {
        Vec3 speed = getDeltaMovement();
        super.tick();
        if (isRemoved()) return;
        // Unless something has just thrown it back.
        if (getDeltaMovement().dot(speed) > 0.0D) setDeltaMovement(speed);
        if (level().isClientSide() || tickCount < fuse) return;
        createImpact();
        discard();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && EntityPartCompat.whole(target) != getOwner();
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.FLAME;
    }

    @Override
    protected void onHit(HitResult result) {
        if (tickCount <= 5) return;
        super.onHit(result);
        if (level().isClientSide()) return;
        createImpact();
        discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide()) {
            result.getEntity().hurt(ACDamageTypes.projectile(this, ACDamageTypes.DREAD), 4.0F);
            DamageCompat.endCooldown(result.getEntity());
        }
    }

    private void createImpact() {
        AreaEffectCloud cloud = new AreaEffectCloud(level(), getX(), getY(), getZ());
        if (getOwner() instanceof LivingEntity owner) cloud.setOwner(owner);
        cloud.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, 400, 0));
        cloud.setRadius(2.0F);
        cloud.setDuration(200 + random.nextInt(200));
        cloud.setRadiusPerTick((3.0F - cloud.getRadius()) / cloud.getDuration());
        level().addFreshEntity(cloud);
        level().playSound(null, blockPosition(), SoundEvents.DRAGON_FIREBALL_EXPLODE,
            SoundSource.HOSTILE, 1.0F, random.nextFloat() * 0.1F + 0.9F);
        level().explode(this, getX(), getY() + 1.0D, getZ(), 3.0F, Level.ExplosionInteraction.NONE);
    }
}
