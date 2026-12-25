package com.shinoow.abyssalcraft.core.energy;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** An item that stores energy and shows how much. */
public class PotentialEnergyItem extends ItemCompat implements IEnergyContainerItem {

    private final int maxEnergy;

    public PotentialEnergyItem(int maxEnergy) {
        this(maxEnergy, ItemCompat.properties());
    }

    protected PotentialEnergyItem(int maxEnergy, Properties properties) {
        super(properties.stacksTo(1));
        this.maxEnergy = maxEnergy;
    }

    @Override
    public int getMaxEnergy(ItemStack stack) {
        return maxEnergy;
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.abyssalcraft.potential_energy", (int) getContainedEnergy(stack), maxEnergy)
            .withStyle(ChatFormatting.AQUA));
    }
}
