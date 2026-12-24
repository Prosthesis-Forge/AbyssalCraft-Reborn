package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.IgniteCompat;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimatableManager;

/** The goals, sounds and base attributes that all ghouls share. */
public abstract class AbstractGhoul extends ModeledMob {


    protected AbstractGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.walker(this, controllers);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(3, new FleeSunGoal(this, 1.0D));
    }

    protected static AttributeSupplier.Builder ghoulAttributes(double health, double damage) {
        return createAttributes(health, damage, 0.23D).add(Attributes.FOLLOW_RANGE, 42.0D);
    }

    protected final void burnInSunlightWhenConfigured() {
        if (ACConfig.ghouls_burn.get() && isSunBurnTick()) IgniteCompat.ignite(this, 8);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("ghoul.normal.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("ghoul.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("ghoul.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
}
