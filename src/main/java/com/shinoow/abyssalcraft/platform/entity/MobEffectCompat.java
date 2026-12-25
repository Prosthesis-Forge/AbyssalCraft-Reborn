package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Supplier;

//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
*///?}

/** Effects, and creating, reading and removing them. */
public final class MobEffectCompat {

    private MobEffectCompat() {}

    public interface Tick {
        void apply(LivingEntity entity, int amplifier);
    }

    /** A mob effect whose per-tick behaviour is a callback; ticks every tick. */
    public static final class ACMobEffect extends MobEffect {

        private final Tick tick;

        public ACMobEffect(MobEffectCategory category, int color, Tick tick) {
            super(category, color);
            this.tick = tick;
        }

        //? if forge {
        @Override
        public void applyEffectTick(LivingEntity entity, int amplifier) {
            tick.apply(entity, amplifier);
        }

        @Override
        public boolean isDurationEffectTick(int duration, int amplifier) {
            return true;
        }
        //?} else {
        /*@Override
        public boolean applyEffectTick(/^? if >=26.1 {^//^ServerLevel level, ^//^?}^/LivingEntity entity, int amplifier) {
            tick.apply(entity, amplifier);
            return true;
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return true;
        }
        *///?}
    }

    /** Build a {@link MobEffectInstance} for {@code effect}. */
    public static MobEffectInstance effectInstance(Supplier<MobEffect> effect, int duration, int amplifier) {
        //? if forge {
        return new MobEffectInstance(effect.get(), duration, amplifier);
        //?} else {
        /*return new MobEffectInstance(
                net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get()), duration, amplifier);
        *///?}
    }

    public static boolean hasEffect(LivingEntity entity, Supplier<MobEffect> effect) {
        //? if forge {
        return entity.hasEffect(effect.get());
        //?} else {
        /*return entity.hasEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get()));
        *///?}
    }

    public static MobEffectInstance getEffect(LivingEntity entity, Supplier<MobEffect> effect) {
        //? if forge {
        return entity.getEffect(effect.get());
        //?} else {
        /*return entity.getEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get()));
        *///?}
    }

    public static boolean removeEffect(LivingEntity entity, Supplier<MobEffect> effect) {
        //? if forge {
        return entity.removeEffect(effect.get());
        //?} else {
        /*return entity.removeEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get()));
        *///?}
    }

    /** An effect of the game that shows its icon but no particles. */
    public static MobEffectInstance quiet(
            //? if >=1.21 {
            /*Holder<MobEffect> effect,
            *///?} else {
            MobEffect effect,
            //?}
            int duration, int amplifier) {
        return new MobEffectInstance(effect, duration, amplifier, false, false, true);
    }

    /** Build an instance from a vanilla effect constant (raw value on 1.20, holder on 1.21). */
    public static MobEffectInstance vanillaEffect(
            //? if >=1.21 {
            /*Holder<MobEffect> effect,
            *///?} else {
            MobEffect effect,
            //?}
            int duration, int amplifier) {
        //? if forge {
        return new MobEffectInstance(effect, duration, amplifier);
        //?} else {
        /*return new MobEffectInstance(effect, duration, amplifier);
        *///?}
    }
}
