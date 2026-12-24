package com.shinoow.abyssalcraft.core.menu;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.core.machine.MachineBlockEntity;

/** A slot that only gives, and gives the player the experience for what they take. */
final class MachineResultSlot extends Slot {

    private int taken;

    MachineResultSlot(Container container, int index, int x, int y) {
        super(container, index, x, y);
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
