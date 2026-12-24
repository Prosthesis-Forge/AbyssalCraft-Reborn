package com.shinoow.abyssalcraft.content.plague;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Passes the plagues on to everyone who is not immune to them. */
public final class Infection {

    /** How long a plague lasts that a blow, a touch or a missile passes on. */
    public static final int CAUGHT_TICKS = 100;

    private Infection() {}

    public static void coralium(Entity victim) {
        coralium(victim, CAUGHT_TICKS);
    }

    public static void coralium(Entity victim, int ticks) {
        if (victim instanceof LivingEntity living && !EffectHooks.isCoraliumImmune(living)) {
            living.addEffect(MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, ticks, 0));
        }
    }

    /** The carriers of the coralium plague pass it on outside of the wasteland only when the config says so. */
    public static void byCarrierOfCoralium(Entity victim) {
        if (ACConfig.shouldInfect.get() || victim.level().dimension() == ACDimensions.ABYSSAL_WASTELAND) coralium(victim);
    }

    public static void dread(Entity victim) {
        dread(victim, CAUGHT_TICKS);
    }

    public static void dread(Entity victim, int ticks) {
        if (victim instanceof LivingEntity living && !EffectHooks.isDreadImmune(living)) {
            living.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, ticks, 0));
        }
    }
}
