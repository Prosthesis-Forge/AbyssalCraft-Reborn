package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.behavior.ShadowEntityEffects;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * A common creature of the shadow. In the dark it lies on the ground as nothing but a shadow, glides after its victim and
 * rises close to it. In the light it can do neither, and is slower and weaker.
 */
public abstract class ShadowMob extends ModeledMob {

    /** Flat on the ground, where the creature is fast but cannot strike. */
    public static final String GLIDE = "misc.glide";

    private static final ResourceLocation SWIFTNESS = ACRef.id("gliding_shadow");
    private static final ResourceLocation WEAKNESS = ACRef.id("shadow_in_the_light");
    private static final double GLIDING_BONUS = 0.5D;
    /** What a shadow loses of its speed and of its blows in the light. */
    private static final double LOSS = 1.0D / 3.0D;
    /** Light of this strength is too much for a shadow. */
    private static final int BRIGHT = 8;
    /** A shadow glides only to somebody who is farther away than this. */
    private static final double FAR = 6.0D;
    /** How close a player wakes a shadow that lies on the ground. */
    private static final double WAKING = 5.0D;
    private static final int CALM = 120;
    /** For so many ticks a shadow without a victim lies in wait, and as long it roams. */
    private static final int SHIFT = 800;
    /** Most of a blow against a flat shadow meets the ground. */
    private static final float FLAT = 0.5F;

    private boolean lit;

    /** @param rising how many ticks it takes to rise from the ground */
    protected ShadowMob(EntityType<? extends Monster> type, Level level, int rising) {
        super(type, level);
        moves().add(GLIDE).lastsUntilStopped().whileWalking()
            .onStart(() -> {
                Blows.sound(this, "block.sculk_catalyst.bloom", 0.6F, 0.6F);
                AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), SWIFTNESS, GLIDING_BONUS, true);
            })
            .onEnd(() -> AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), SWIFTNESS, 0.0D, false));
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(rising, 0, 0).onCommand().onStart(() -> {
            Blows.sound(this, "entity.phantom.flap", 1.0F, 0.5F);
            Blows.cloud(this, ParticleTypes.LARGE_SMOKE, position(), 8, getBbWidth() * 0.5D, 0.02D);
        });
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new RestGoal<>(this, WAKING, CALM, this::liesInWait));
        Fighting.begin(this, goalSelector, 1.0D);
    }

    private boolean liesInWait() {
        return !lit && onGround() && (level().getGameTime() / SHIFT + getId()) % 2 == 0;
    }

    public final boolean isGliding() {
        return moves().is(GLIDE);
    }

    /** Whether it stands in light that weakens it. Only the server knows. */
    protected final boolean isLit() {
        return lit;
    }

    /** What a move makes of the damage of the creature here. */
    protected final float strength(float share) {
        return lit ? share * (float) (1.0D - LOSS) : share;
    }

    /** How close to its victim a gliding shadow rises. */
    protected abstract double rises();

    /** Comes out of the ground at the end of a glide. */
    protected void rise(LivingEntity target) {
        moves().start(RestGoal.RISE);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if ((tickCount + getId()) % 10 == 0) feelLight();
        LivingEntity target = getTarget();
        boolean hunts = target != null && target.isAlive() && !lit && !isInWater() && !isPassenger();
        if (isGliding()) {
            if ((tickCount + getId()) % 14 == 0) Blows.sound(this, "particle.soul_escape", 0.7F, 0.5F);
            if (!hunts || Reach.gap(this, target) <= rises()) rise(target);
        } else if (hunts && onGround() && moves().current() == null && Reach.gap(this, target) > FAR) {
            moves().start(GLIDE);
        }
    }

    /** Whether a place is too light for a shadow. */
    protected final boolean isBright(BlockPos place) {
        return level().getMaxLocalRawBrightness(place) >= BRIGHT;
    }

    private void feelLight() {
        boolean now = isBright(blockPosition());
        if (now == lit) return;
        lit = now;
        AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), WEAKNESS, -LOSS, lit);
        if (isGliding() && lit) Blows.sound(this, "block.fire.extinguish", 0.6F, 0.7F);
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        return super.takeDamage(source, isGliding() ? amount * FLAT : amount);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        ShadowEntityEffects.tickParticles(this);
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        ShadowEntityEffects.equipHalloweenHead(this);
        moves().start(RestGoal.RISE);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    /** Whispers. */
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.vanilla("particle.soul_escape");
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
