package com.shinoow.abyssalcraft.core.item;

import net.minecraft.world.item.ItemStack;

/** An item that holds other items. Such items may not be put into one another. */
public interface PortableContainerItem {

    /** Whether a stack holds items of its own, those of other mods and shulker boxes included. */
    static boolean isContainer(ItemStack stack) {
        return stack.getItem() instanceof PortableContainerItem || !stack.getItem().canFitInsideContainerItems();
    }
}
