package com.shinoow.abyssalcraft.core.menu;

import com.shinoow.abyssalcraft.core.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A slot that only gives, and gives the player the experience for what they take. */
final class MachineResultSlot extends MenuSlot {

    private int taken;

    MachineResultSlot(Container container, int index, int x, int y) {
        super(SlotUse.RESULT, container, index, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack remove(int amount) {
        ItemStack removed = super.remove(amount);
        taken += removed.getCount();
        return removed;
    }

    @Override
    protected void onQuickCraft(ItemStack stack, int amount) {
        taken += amount;
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        if (container instanceof MachineBlockEntity machine) machine.giveExperience(player, getContainerSlot(), taken);
        taken = 0;
        super.onTake(player, stack);
    }
}
