package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.core.menu.MenuValues;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The slots of a block that takes energy out of one item and puts it into another. */
public abstract class EnergyStorageMenu extends ContainerMenuBase {

    private final Container storage;

    protected EnergyStorageMenu(MenuType<?> type, int windowId, Inventory inventory, Container storage, MenuValues values) {
        super(type, windowId, 2);
        checkContainerSize(storage, 2);
        this.storage = storage;
        addSlot(createInputSlot(storage));
        addSlot(createOutputSlot(storage));
        addPlayerInventory(inventory, 84);
        show(values);
    }

    protected Slot createInputSlot(Container container) {
        return energySlot(container, 0, 44);
    }

    protected Slot createOutputSlot(Container container) {
        return energySlot(container, 1, 116);
    }

    private static Slot energySlot(Container container, int index, int x) {
        return new MenuSlot(SlotUse.STORAGE, container, index, x, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof IEnergyContainerItem;
            }
        };
    }

    public int potentialEnergy() {
        return value(0);
    }

    public int maxPotentialEnergy() {
        return value(1);
    }

    @Override
    public boolean stillValid(Player player) {
        return storage.stillValid(player);
    }
}
