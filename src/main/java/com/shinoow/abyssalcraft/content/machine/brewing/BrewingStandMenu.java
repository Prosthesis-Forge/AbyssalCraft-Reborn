package com.shinoow.abyssalcraft.content.machine.brewing;

import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.platform.machine.BrewingHooksCompat;

import java.util.stream.IntStream;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Three potions, what is brewed into them, the fuel, and the finished potions on their way to the next stand. */
public final class BrewingStandMenu extends ContainerMenuBase {

    private final Container stand;
    private final ContainerData data;

    public BrewingStandMenu(int windowId, Inventory inventory, Container stand, ContainerData data) {
        super(BrewingStands.BREWING_STAND_MENU.get(), windowId, BrewingStandBlockEntity.SLOT_COUNT);
        checkContainerSize(stand, BrewingStandBlockEntity.SLOT_COUNT);
        checkContainerDataCount(data, BrewingStandBlockEntity.DATA_COUNT);
        this.stand = stand;
        this.data = data;
        Level level = inventory.player.level();
        addSlot(new BrewingSlot(level, 0, 56, 51));
        addSlot(new BrewingSlot(level, 1, 79, 58));
        addSlot(new BrewingSlot(level, 2, 102, 51));
        addSlot(new BrewingSlot(level, BrewingStandBlockEntity.SLOT_INGREDIENT, 79, 17));
        addSlot(new BrewingSlot(level, BrewingStandBlockEntity.SLOT_FUEL, 17, 17));
        for (int potion = 0; potion < BrewingStandBlockEntity.POTIONS; potion++) {
            addSlot(new BrewingSlot(level, BrewingStandBlockEntity.SLOT_FINISHED + potion, 152, 17 + potion * 18));
        }
        addPlayerInventory(inventory, 84);
        addDataSlots(data);
    }

    /** The menu of the client, which the server fills. */
    public BrewingStandMenu(int windowId, Inventory inventory) {
        this(windowId, inventory, new SimpleContainer(BrewingStandBlockEntity.SLOT_COUNT),
            new SimpleContainerData(BrewingStandBlockEntity.DATA_COUNT));
    }

    private final class BrewingSlot extends Slot {

        private final Level level;

        BrewingSlot(Level level, int index, int x, int y) {
            super(stand, index, x, y);
            this.level = level;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return BrewingStandBlockEntity.accepts(level, getContainerSlot(), stack);
        }

        @Override
        public int getMaxStackSize() {
            return BrewingStandBlockEntity.holdsPotion(getContainerSlot()) ? 1 : super.getMaxStackSize();
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            if (BrewingStandBlockEntity.holdsPotion(getContainerSlot())) BrewingHooksCompat.onPlayerBrewed(player, stack);
            super.onTake(player, stack);
        }
    }

    /** How much of the work is done, from 0 to 1. */
    public float brewProgress() {
        return brewTime() == 0 ? 0.0F : 1.0F - (float) brewTime() / BrewingStandBlockEntity.BREW_DURATION;
    }

    public int fuel() {
        return data.get(BrewingStandBlockEntity.DATA_FUEL);
    }

    /** The ticks that are left. */
    public int brewTime() {
        return data.get(BrewingStandBlockEntity.DATA_BREW_TIME);
    }

    /** Blaze powder is fuel first, although potions are brewed with it too. */
    @Override
    protected IntStream quickMoveOrder() {
        return IntStream.of(BrewingStandBlockEntity.SLOT_FUEL, BrewingStandBlockEntity.SLOT_INGREDIENT, 0, 1, 2);
    }

    @Override
    public boolean stillValid(Player player) {
        return stand.stillValid(player);
    }
}
