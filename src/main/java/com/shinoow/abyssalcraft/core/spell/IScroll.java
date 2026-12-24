package com.shinoow.abyssalcraft.core.spell;

import net.minecraft.world.item.ItemStack;

/** An item that spells can be written on. */
public interface IScroll {

    ScrollType getScrollType(ItemStack stack);
}
