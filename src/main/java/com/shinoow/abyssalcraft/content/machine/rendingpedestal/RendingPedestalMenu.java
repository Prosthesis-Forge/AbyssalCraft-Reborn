package com.shinoow.abyssalcraft.content.machine.rendingpedestal;

import java.util.stream.IntStream;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;

/** The staff, the item it draws energy from, and the results. */
public final class RendingPedestalMenu extends ContainerMenuBase {

    private static final int[] RESULT_X = {73, 94, 114, 135};

    private final Container pedestal;
    private final ContainerData data;

    public RendingPedestalMenu(int windowId, Inventory inventory, Container pedestal, ContainerData data) {
        super(RendingPedestals.RENDING_PEDESTAL_MENU.get(), windowId, RendingPedestalBlockEntity.SLOT_COUNT);
        checkContainerSize(pedestal, RendingPedestalBlockEntity.SLOT_COUNT);
        checkContainerDataCount(data, RendingPedestalBlockEntity.DATA_COUNT);
        this.pedestal = pedestal;
        this.data = data;
        addSlot(new PedestalSlot(RendingPedestalBlockEntity.SLOT_ENERGY, 26, 52));
        addSlot(new PedestalSlot(RendingPedestalBlockEntity.SLOT_STAFF, 26, 21));
        for (int result = 0; result < RendingPedestalBlockEntity.RESULTS; result++) {
            addSlot(new PedestalSlot(RendingPedestalBlockEntity.SLOT_RESULT + result, RESULT_X[result], 52));
        }
        addPlayerInventory(inventory, 84);
        addDataSlots(data);
    }

    /** The menu of the client, which the server fills. */
    public RendingPedestalMenu(int windowId, Inventory inventory) {
        this(windowId, inventory, new SimpleContainer(RendingPedestalBlockEntity.SLOT_COUNT),
            new SimpleContainerData(RendingPedestalBlockEntity.DATA_COUNT));
    }

    private final class PedestalSlot extends Slot {

        PedestalSlot(int index, int x, int y) {
            super(pedestal, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return RendingPedestalBlockEntity.accepts(getContainerSlot(), stack);
        }
    }

    /** What the pedestal holds of the energy with the given place in the list. */
    public int stored(int energy) {
        return data.get(energy);
    }

    public int potentialEnergy() {
        return data.get(RendingPedestalBlockEntity.DATA_PE);
    }

    /** A staff holds Potential Energy too, so it is tried as the staff first. */
    @Override
    protected IntStream quickMoveOrder() {
        return IntStream.of(RendingPedestalBlockEntity.SLOT_STAFF, RendingPedestalBlockEntity.SLOT_ENERGY);
    }

    @Override
    public boolean stillValid(Player player) {
        return pedestal.stillValid(player);
    }
}
