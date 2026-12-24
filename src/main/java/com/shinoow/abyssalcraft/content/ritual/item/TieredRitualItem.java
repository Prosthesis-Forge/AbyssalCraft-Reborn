package com.shinoow.abyssalcraft.content.ritual.item;

import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** An item for rituals that names its tier. */
public class TieredRitualItem extends ItemCompat {

    private final int tier;

    public TieredRitualItem(int tier) {
        super(new Item.Properties().stacksTo(1));
        this.tier = tier;
    }

    public int tier() {
        return tier;
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.tiereditem.tier", tier));
    }
}
