package com.shinoow.abyssalcraft.content.machine.researchtable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;

/** Menu of the research table. */
public class ResearchTableMenu extends ContainerMenuBase {

    public ResearchTableMenu(MenuType<?> type, int windowId, Inventory playerInv) {
        super(type, windowId, 0);
        addPlayerInventory(playerInv, 156);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
