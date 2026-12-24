package com.shinoow.abyssalcraft.content.creature.mob;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;

import software.bernie.geckolib.core.animation.AnimatableManager;

/** A golem of abyssalnite. The pure ones and the dreaded ones hunt each other, and both hunt players. */
public class Golem extends ModeledMob {

    public Golem(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.walker(this, controllers);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Golem.class, 10, true, false,
            other -> other.getType() != getType()));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    /** Its blows pass on the dread plague. */
    public static final class Dreaded extends Golem {

        public Dreaded(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean doHurtTarget(Entity target) {
            boolean hurt = super.doHurtTarget(target);
            if (hurt) Infection.dread(target);
            return hurt;
        }
    }
}
