package com.shinoow.abyssalcraft.compat.jei;

import net.minecraft.world.item.ItemStack;

/** A fuel and its burn time, as JEI shows it. */
public record FuelRecipe(ItemStack fuel, int burnTime) {
}
