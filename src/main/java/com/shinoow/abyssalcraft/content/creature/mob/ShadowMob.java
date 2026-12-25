package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.creature.behavior.ShadowEntityEffects;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** One of the three common creatures of the shadow. The beast also breathes shadow. */
public final class ShadowMob extends ModeledMob {

    enum Size {
        CREATURE(20.0D, 6.0D, 16.0D, 0.2D),
        MONSTER(40.0D, 8.0D, 42.0D, 0.2D),
        BEAST(60.0D, 10.0D, 42.0D, 0.3D);

        final double health;
        final double damage;
        final double sight;
        final double steadiness;

        Size(double health, double damage, double sight, double steadiness) {
            this.health = health;
            this.damage = damage;
            this.sight = sight;
            this.steadiness = steadiness;
        }

        AttributeSupplier.Builder attributes() {
            return createAttributes(health, damage, 0.25D)
                .add(Attributes.FOLLOW_RANGE, sight)
                .add(Attributes.KNOCKBACK_RESISTANCE, steadiness);
        }
    }

    private final Size size;

    ShadowMob(EntityType<? extends Monster> type, Level level, Size size) {
        super(type, level);
        this.size = size;
        if (size == Size.BEAST) breathes(Breath.Kind.SHADOW_BEAST);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        ShadowEntityEffects.tickParticles(this);
    }

    @Override
    public void beforeBlow(Entity target) {
        if (size == Size.BEAST) {
            EntityCompat.swing(this, InteractionHand.MAIN_HAND);
            EntityCompat.swing(this, InteractionHand.OFF_HAND);
        }
        super.beforeBlow(target);
    }

    @Override
    protected float piercingDamage() {
        return size == Size.BEAST ? 3.0F : 1.5F;
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        ShadowEntityEffects.equipHalloweenHead(this);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("shadow.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("shadow.death");
    }
}
