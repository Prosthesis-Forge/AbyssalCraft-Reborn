package com.shinoow.abyssalcraft.content.ritual;

import net.minecraft.world.item.ItemStack;

/** A block entity that holds one offering for a ritual altar. */
public interface RitualPedestal {

    /** The offering currently on this pedestal (may be {@link ItemStack#EMPTY}). */
    ItemStack getOffering();

    /** Consume {@code count} items and retain any crafting remainder such as an empty bucket. */
    void consumeOffering(int count);

    default void consumeOffering() {
        consumeOffering(1);
    }
}
