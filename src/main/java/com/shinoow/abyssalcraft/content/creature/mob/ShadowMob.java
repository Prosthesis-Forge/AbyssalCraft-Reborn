package com.shinoow.abyssalcraft.content.creature.mob;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.behavior.BreathAttack;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.behavior.ShadowEntityEffects;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;

/** One of the three common creatures of the shadow. The beast also breathes shadow. */
public final class ShadowMob extends ModeledMob {

    private static final int BREATHING_TICKS = 100;
    private static final int COOLDOWN_TICKS = 300;
    private static final BreathAttack SHADOW_BREATH = new BreathAttack(ACDamageTypes.SHADOW, 4.0D, 8.0D, 4.5F, 1.0F,
        CreatureKinds::isShadow, (victim, aimedAt) -> {
            int ticks = aimedAt ? 200 : 100;
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks));
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1));
        });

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
            return createAttributes(health, damage, 0.7D)
                .add(Attributes.FOLLOW_RANGE, sight)
                .add(Attributes.KNOCKBACK_RESISTANCE, steadiness);
        }
    }

    private final Size size;
    /** Counts down while the beast breathes, and below zero until it can breathe again. */
    private int breath = -COOLDOWN_TICKS;

    ShadowMob(EntityType<? extends Monster> type, Level level, Size size) {
        super(type, level);
        this.size = size;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        ShadowEntityEffects.tickParticles(this);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (size != Size.BEAST) return;
        LivingEntity target = getTarget();
        if (target != null && breath <= -COOLDOWN_TICKS && distanceToSqr(target) <= 64.0D) breath = BREATHING_TICKS;
        if (breath > 0) {
            setDeltaMovement(getDeltaMovement().multiply(0.05D, 1.0D, 0.05D));
            if (tickCount % 5 == 0) {
                playSound(SoundEvents.GHAST_SHOOT, 0.5F + getRandom().nextFloat(),
                    getRandom().nextFloat() * 0.7F + 0.3F);
            }
            SHADOW_BREATH.breathe(this);
        }
        if (breath > -COOLDOWN_TICKS) breath--;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (size == Size.BEAST) {
            swing(InteractionHand.MAIN_HAND);
            swing(InteractionHand.OFF_HAND);
        }
        return super.doHurtTarget(target);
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
    protected void saveData(DataWriter out) {
        super.saveData(out);
        if (size == Size.BEAST) out.putInt("BreathTimer", breath);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        if (in.has("BreathTimer")) breath = in.getInt("BreathTimer");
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
