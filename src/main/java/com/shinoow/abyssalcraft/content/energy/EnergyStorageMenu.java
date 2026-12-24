package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The slots of a block that takes energy out of one item and puts it into another. */
public abstract class EnergyStorageMenu extends ContainerMenuBase {

    protected final Container storage;
    protected final ContainerData data;

    protected EnergyStorageMenu(MenuType<?> type, int windowId, Inventory inventory,
                                Container storage, ContainerData data) {
        super(type, windowId, 2);
        checkContainerSize(storage, 2);
        this.storage = storage;
        this.data = data;
        addSlot(createInputSlot(storage));
        addSlot(createOutputSlot(storage));
        addPlayerInventory(inventory, 84);
        addDataSlots(data);
    }

    protected Slot createInputSlot(Container container) {
        return new Slot(container, 0, 44, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof IEnergyContainerItem;
            }
        };
    }

    protected Slot createOutputSlot(Container container) {
        return new Slot(container, 1, 116, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof IEnergyContainerItem;
            }
        };
    }

    public int potentialEnergy() {
        return data.get(0);
    }

    public int maxPotentialEnergy() {
        return data.get(1);
    }

    @Override
    public boolean stillValid(Player player) {
        return storage.stillValid(player);
    }
}
