package com.shinoow.abyssalcraft.content.creature.client.look;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Creatures of the shadow are solid in the dark and fade in the light. */
final class Shade {

    /** What is left of them in full daylight. */
    private static final float FAINTEST = 0.2F;

    private Shade() {}

    static float opacity(LivingEntity creature, float partialTick) {
        return Mth.clamp(1.0F - creature.getLightLevelDependentMagicValue(), FAINTEST, 1.0F);
    }
}
