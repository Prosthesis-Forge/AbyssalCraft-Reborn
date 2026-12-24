package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.menu.MenuValues;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;

public final class EnergyContainerMenu extends EnergyStorageMenu {

    public EnergyContainerMenu(int windowId, Inventory inventory, Container storage, MenuValues values) {
        super(EnergyBlocks.ENERGY_CONTAINER_MENU.get(), windowId, inventory, storage, values);
    }

    public EnergyContainerMenu(int windowId, Inventory inventory, FriendlyByteBuf ignored) {
        this(windowId, inventory, new SimpleContainer(2), new MenuValues(2));
    }
}
