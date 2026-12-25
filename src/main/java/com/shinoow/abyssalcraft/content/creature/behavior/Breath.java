package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The breath of a creature. Once its target is close, the creature stands still and breathes for some seconds, and then
 * has to rest. The breath hurts whom the creature looks at, and now and then those close to it.
 */
public final class Breath {

    /** The entity event that lets the clients show one tick of a breath. */
    public static final byte EVENT = 23;
    private static final double SPLASH = 2.0D;

    private enum Element {

        DREAD(ACDamageTypes.DREAD, EffectHooks::isDreadImmune, () -> ModSounds.event("dreadguard.barf"), 30,
            () -> List.of(crumbs("dreaded_shard_of_abyssalnite"), crumbs("dread_fragment"))),
        SHADOW(ACDamageTypes.SHADOW, CreatureKinds::isShadow, () -> SoundEvents.GHAST_SHOOT, 0,
            () -> List.of(ParticleTypes.LARGE_SMOKE));

        private final ResourceKey<DamageType> damage;
        private final Predicate<LivingEntity> immune;
        private final Supplier<SoundEvent> sound;
        /** The sound is a long one and must not outlast the breath by too much. */
        private final int silentEnd;
        private final Supplier<List<ParticleOptions>> particles;

        Element(ResourceKey<DamageType> damage, Predicate<LivingEntity> immune, Supplier<SoundEvent> sound, int silentEnd,
                Supplier<List<ParticleOptions>> particles) {
            this.damage = damage;
            this.immune = immune;
            this.sound = sound;
            this.silentEnd = silentEnd;
            this.particles = particles;
        }

        private static ParticleOptions crumbs(String item) {
            return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id(item))));
        }
    }

    /** What the breath does to a creature it has hurt. */
    @FunctionalInterface
    private interface Effect {
        void apply(LivingEntity victim, boolean aimedAt);
    }

    public enum Kind {

        CHAGAROTH(Element.DREAD, 150, 200, 16.0D, 28.0D, 7.5F, 2.0F, 75, 0.12D,
            (victim, aimedAt) -> victim.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, 200, 1))),
        DREADGUARD(Element.DREAD, 60, 200, 8.0D, 12.0D, 4.5F, 1.0F, 15, 0.05D, (victim, aimedAt) -> Infection.dread(victim)),
        SACTHOTH(Element.SHADOW, 100, 300, 8.0D, 12.0D, 7.5F, 1.0F, 45, 0.05D, Kind::darken),
        SHADOW_BEAST(Element.SHADOW, 100, 300, 8.0D, 12.0D, 4.5F, 1.0F, 15, 0.05D, Kind::darken);

        private final Element element;
        private final int ticks;
        private final int rest;
        /** How close the target has to be. The breath reaches half as far at least. */
        private final double range;
        private final double reach;
        /** The distance at which the breath no longer hurts, and the damage for each block that a victim is closer. */
        private final float strength;
        private final float damage;
        private final int particles;
        private final double spread;
        private final Effect effect;

        Kind(Element element, int ticks, int rest, double range, double reach, float strength, float damage,
             int particles, double spread, Effect effect) {
            this.element = element;
            this.ticks = ticks;
            this.rest = rest;
            this.range = range;
            this.reach = reach;
            this.strength = strength;
            this.damage = damage;
            this.particles = particles;
            this.spread = spread;
            this.effect = effect;
        }

        private static void darken(LivingEntity victim, boolean aimedAt) {
            int ticks = aimedAt ? 200 : 100;
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks));
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1));
        }
    }

    private final Mob owner;
    private final Kind kind;
    /** Counts down while the creature breathes, and below zero until it can breathe again. */
    private int timer;

    public Breath(Mob owner, Kind kind) {
        this.owner = owner;
        this.kind = kind;
        timer = -kind.rest;
    }

    public int timer() {
        return timer;
    }

    public void setTimer(int timer) {
        this.timer = timer;
    }

    public void tick() {
        LivingEntity target = owner.getTarget();
        if (timer <= -kind.rest && target != null && target.isAlive() && owner.closerThan(target, kind.range)) timer = kind.ticks;
        if (timer > 0) breathe();
        if (timer > -kind.rest) timer--;
    }

    private void breathe() {
        RandomSource random = owner.getRandom();
        owner.setDeltaMovement(owner.getDeltaMovement().multiply(0.05D, 1.0D, 0.05D));
        owner.level().broadcastEntityEvent(owner, EVENT);
        if (owner.tickCount % 5 == 0 && timer > kind.element.silentEnd) {
            owner.playSound(kind.element.sound.get(), 0.5F + random.nextFloat(), 0.3F + random.nextFloat() * 0.6F);
        }
        if (owner.getTarget() != null) owner.getLookControl().setLookAt(owner.getTarget(), 30.0F, 30.0F);
        LivingEntity target = lookedAt();
        if (target == null) return;
        DamageSource source = ACDamageTypes.source(owner, kind.element.damage);
        for (LivingEntity victim : owner.level().getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(SPLASH), this::canHit)) {
            boolean aimedAt = victim == target;
            if (!aimedAt && random.nextInt(3) != 0) continue;
            float amount = (kind.strength - owner.distanceTo(victim)) * kind.damage;
            if (amount > 0.0F && DamageCompat.hurt(victim, source, amount)) kind.effect.apply(victim, aimedAt);
        }
    }

    @Nullable
    private LivingEntity lookedAt() {
        double shortest = kind.range / 2.0D;
        Vec3 start = owner.getEyePosition();
        Vec3 end = start.add(owner.getViewVector(1.0F).scale(shortest + owner.getRandom().nextDouble() * (kind.reach - shortest)));
        HitResult wall = owner.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, owner));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(owner, start, end,
            owner.getBoundingBox().expandTowards(end.subtract(start)).inflate(SPLASH),
            entity -> entity instanceof LivingEntity living && canHit(living), start.distanceToSqr(end));
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    private boolean canHit(LivingEntity entity) {
        return entity != owner && entity.isAlive() && !kind.element.immune.test(entity);
    }

    /** Shows one tick of the breath on a client. */
    public void show() {
        for (ParticleOptions particle : kind.element.particles.get()) {
            blow(owner, owner.getBbWidth() * 0.5D, particle, kind.particles, kind.spread, 0.5D, kind.reach / 24.0D + 0.5D);
        }
    }

    /**
     * Blows particles in the direction in which a creature looks.
     *
     * @param ahead   how far from the eyes they start
     * @param spread  how much they stray from the direction
     * @param slowest the speed of the slowest of them, in blocks per tick
     */
    public static void blow(LivingEntity owner, double ahead, ParticleOptions particle, int count, double spread,
                            double slowest, double fastest) {
        if (!ACConfig.particleEntity.get()) return;
        RandomSource random = owner.getRandom();
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 start = owner.getEyePosition().add(look.scale(ahead));
        for (int index = 0; index < count; index++) {
            Vec3 motion = look.add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread)
                .scale(slowest + random.nextDouble() * (fastest - slowest));
            owner.level().addParticle(particle, start.x + random.nextDouble() - 0.5D, start.y + random.nextDouble() - 0.5D,
                start.z + random.nextDouble() - 0.5D, motion.x, motion.y, motion.z);
        }
    }
}
