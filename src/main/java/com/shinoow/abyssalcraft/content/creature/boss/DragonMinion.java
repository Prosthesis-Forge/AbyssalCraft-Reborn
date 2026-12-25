package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimatableManager;

/** Multipart flying spectral Dragon Minion. */
public final class DragonMinion extends EliteMob implements EntityPartCompat.Parent, Dragon {

    private final DragonFlightController<DragonMinion> dragon = new DragonFlightController<>(this, false);

    public DragonMinion(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.DRAGON_MINION);
        noPhysics = true;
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
    protected boolean isFlyingGiant() {
        return true;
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
        return super.takeDamage(source, dragon.adjustedPartDamage(part, amount));
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.takeDamage(source, amount);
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
}
