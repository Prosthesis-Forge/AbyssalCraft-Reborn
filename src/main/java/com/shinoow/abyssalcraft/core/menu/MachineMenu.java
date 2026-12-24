package com.shinoow.abyssalcraft.core.menu;

import java.util.stream.IntStream;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.core.recipe.RecipeFinder;

/** The slots of a {@link Machine}, its progress and its fire. */
public final class MachineMenu extends ContainerMenuBase {

    private static final int INVENTORY_Y = 84;

    private final Machine machine;
    private final Container container;
    private final ContainerData data;

    public MachineMenu(Machine machine, int windowId, Inventory inventory, Container container, ContainerData data) {
        super(machine.menu().get(), windowId, MachineBlockEntity.SLOT_RESULT + machine.results());
        checkContainerSize(container, contentSlots);
        checkContainerDataCount(data, MachineBlockEntity.DATA_COUNT);
        this.machine = machine;
        this.container = container;
        this.data = data;
        addSlot(new Slot(container, MachineBlockEntity.SLOT_INPUT, 56, 17));
        addSlot(new Slot(container, MachineBlockEntity.SLOT_HELPER, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return machine.isHelper(stack);
            }
        });
        for (int result = 0; result < machine.results(); result++) {
            addSlot(new MachineResultSlot(container, MachineBlockEntity.SLOT_RESULT + result, 116 + result * 18, 35));
        }
        addPlayerInventory(inventory, INVENTORY_Y);
        addDataSlots(data);
    }

    /** The menu of the client, which the server fills. */
    public MachineMenu(Machine machine, int windowId, Inventory inventory) {
        this(machine, windowId, inventory, new SimpleContainer(MachineBlockEntity.SLOT_RESULT + machine.results()),
            new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
    }

    public Machine machine() {
        return machine;
    }

    /** How much of the work is done, from 0 to 1. */
    public float progress() {
        return (float) data.get(MachineBlockEntity.DATA_PROGRESS) / MachineBlockEntity.WHOLE;
    }

    /** How much of the fuel is left, from 0 to 1. */
    public float burn() {
        return (float) data.get(MachineBlockEntity.DATA_BURN) / MachineBlockEntity.WHOLE;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    /** What is fuel or a tool goes there first, even when a recipe wants it too. */
    @Override
    protected IntStream quickMoveOrder() {
        return IntStream.of(MachineBlockEntity.SLOT_HELPER, MachineBlockEntity.SLOT_INPUT);
    }

    @Override
    protected boolean wants(Slot slot, ItemStack stack, Player player) {
        if (slot.getContainerSlot() == MachineBlockEntity.SLOT_HELPER) return machine.isHelper(stack);
        return !machine.isHelper(stack) && RecipeFinder.accepts(player.level(), machine.recipes(), stack);
    }
}
