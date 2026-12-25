package com.shinoow.abyssalcraft.platform.world;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;

//? if >=26.1 {
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}

/** Particles that look like crumbs of an item. */
public final class ItemParticleCompat {

    private ItemParticleCompat() {}

    public static ParticleOptions crumbs(ItemStack stack) {
        return new ItemParticleOption(ParticleTypes.ITEM, /*? if >=26.1 {*//*ItemStackTemplate.fromNonEmptyStack(stack)*//*?} else {*/stack/*?}*/);
    }
}
