package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.plague.Infection;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.platform.entity.ZombieCompat;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.content.creature.base.Hardcore;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.IgniteCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;

public final class AbyssalZombie extends ZombieCompat {

    public AbyssalZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
            .add(Attributes.MAX_HEALTH, 25.0D)
            .add(Attributes.ATTACK_DAMAGE, 6.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.23D)
            .add(Attributes.FOLLOW_RANGE, 42.0D)
            .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(4, new FleeSunGoal(this, 1.0D));
    }

    @Override
    protected boolean isSunSensitive() {
        return true;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        Hardcore.pierce(this, target, 1.5F);
        boolean hurt = super.doHurtTarget(target);
        if (hurt) Infection.byCarrierOfCoralium(target);
        if (hurt && getMainHandItem().isEmpty() && isOnFire()
                && getRandom().nextFloat() < level().getDifficulty().getId() * 0.3F) {
            IgniteCompat.ignite(target, 2 * level().getDifficulty().getId());
        }
        return hurt;
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        setCanPickUpLoot(ACConfig.hardcoreMode.get()
            || getRandom().nextFloat() < 0.55F * difficulty.getSpecialMultiplier());
    }

    @Override
    public boolean wantsToPickUp(ItemStack stack) {
        return !ComplexConfig.mobItemPickupBlacklist().contains(BuiltInRegistries.ITEM.getKey(stack.getItem()))
            && super.wantsToPickUp(stack);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("abyssalzombie.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("abyssalzombie.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("abyssalzombie.death");
    }
}
