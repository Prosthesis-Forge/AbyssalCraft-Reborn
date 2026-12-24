package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimatableManager;

/** Multipart flying Dragon Boss (Asorah successor). */
public final class DragonBoss extends BossMob implements EntityPartCompat.Parent, Dragon {

    private final DragonFlightController<DragonBoss> dragon = new DragonFlightController<>(this, true);

    public DragonBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.DRAGON_BOSS);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        dragon.tick();
        if (!level().isClientSide() || !ACConfig.particleEntity.get()) return;
        for (int index = 0; index < 2; index++) {
            level().addParticle(ParticleTypes.GLOW, getRandomX(0.5D), getRandomY(), getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.flyer(this, controllers);
    }

    @Override
    public float pastYaw(int ticks, float partialTick) {
        return dragon.pastYaw(ticks, partialTick);
    }

    @Override
    public double pastY(int ticks, float partialTick) {
        return dragon.pastY(ticks, partialTick);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public EntityPartCompat.Part<?>[] getParts() {
        return dragon.parts();
    }

    @Override
    public boolean hurtPart(EntityPartCompat.Part<?> part, DamageSource source, float amount) {
        if (!(source.getEntity() instanceof Player) && !source.is(DamageTypes.EXPLOSION)
                && !source.is(DamageTypes.PLAYER_EXPLOSION)) return false;
        return super.hurt(source, dragon.adjustedPartDamage(part, amount));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) && getY() <= 0.0D && !level().isClientSide()) discard();
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        dragon.save(out);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        dragon.load(in);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected void tickACDeath(int deathTick) {
        if (deathTick == 1) level().levelEvent(null, 1018, blockPosition(), 0);
        setPos(getX(), getY() + 0.1D, getZ());
        setYRot(getYRot() + 20.0F);
        yBodyRot = getYRot();
    }

}
