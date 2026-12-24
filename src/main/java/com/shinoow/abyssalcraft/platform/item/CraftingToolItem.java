package com.shinoow.abyssalcraft.platform.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** An item that recipes and machines wear down instead of using it up. */
public class CraftingToolItem extends Item {

    /** {@code properties} must set the durability, which is the number of uses. */
    public CraftingToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return stack.getDamageValue() + 1 < stack.getMaxDamage();
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        ItemStack left = stack.copyWithCount(1);
        left.setDamageValue(stack.getDamageValue() + 1);
        return left;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}
