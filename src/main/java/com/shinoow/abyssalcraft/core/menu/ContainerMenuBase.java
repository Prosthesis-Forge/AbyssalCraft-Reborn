package com.shinoow.abyssalcraft.core.menu;

import com.shinoow.abyssalcraft.platform.item.InventoryCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.IntStream;

/** A menu whose own slots come first, followed by the player's inventory. */
public abstract class ContainerMenuBase extends AbstractContainerMenu {

    private static final int HOTBAR_START = 27;
    private static final int INVENTORY_SLOTS = 36;

    /** The number of slots before the player's inventory. */
    protected final int contentSlots;
    /** The place in the inventory of the item whose menu this is. It stays there while the menu is open. */
    private int heldSlot = -1;
    private MenuValues values;

    protected ContainerMenuBase(MenuType<?> type, int windowId, int contentSlots) {
        super(type, windowId);
        this.contentSlots = contentSlots;
    }

    /** Shows these numbers, which the screen asks for with {@link #value}. */
    protected void show(MenuValues values) {
        this.values = values;
        addDataSlots(values);
    }

    protected int value(int index) {
        return values.value(index);
    }

    /** Adds the player's inventory with its top row at {@code y}. */
    protected void addPlayerInventory(Inventory inventory, int y) {
        for (int slot = 0; slot < HOTBAR_START; slot++) {
            addSlot(new MenuSlot(SlotUse.INVENTORY, inventory, 9 + slot, 8 + slot % 9 * 18, y + slot / 9 * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            addSlot(new MenuSlot(SlotUse.HOTBAR, inventory, slot, 8 + slot * 18, y + 58) {
                @Override
                public boolean mayPickup(Player player) {
                    return getContainerSlot() != heldSlot;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return getContainerSlot() != heldSlot;
                }
            });
        }
    }

    /** Adds the player's inventory to the menu of the item in this hand. */
    protected void addPlayerInventory(Inventory inventory, int y, InteractionHand hand) {
        heldSlot = hand == InteractionHand.MAIN_HAND ? InventoryCompat.selected(inventory) : Inventory.SLOT_OFFHAND;
        addPlayerInventory(inventory, y);
    }

    @Override
    public void clicked(int slot, int button, ClickType click, Player player) {
        if (click != ClickType.SWAP || button != heldSlot) super.clicked(slot, button, click, player);
    }

    /** Moves a stack out of the own slots, into the own slots that want it, or between the inventory and the hotbar. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (!quickMove(player, stack, index)) return ItemStack.EMPTY;
        slot.onQuickCraft(stack, before);
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, before);
        return before;
    }

    private boolean quickMove(Player player, ItemStack stack, int index) {
        int hotbar = contentSlots + HOTBAR_START;
        int end = contentSlots + INVENTORY_SLOTS;
        if (index < contentSlots) return moveItemStackTo(stack, contentSlots, end, true);
        List<Slot> wanting = quickMoveOrder().mapToObj(slots::get).filter(slot -> wants(slot, stack, player)).toList();
        if (!wanting.isEmpty()) return fill(wanting, stack, true) | fill(wanting, stack, false);
        return index < hotbar ? moveItemStackTo(stack, hotbar, end, false) : moveItemStackTo(stack, contentSlots, hotbar, false);
    }

    /** The own slots a shift-click may fill, the best first. */
    protected IntStream quickMoveOrder() {
        return IntStream.range(0, contentSlots);
    }

    /** Whether a shift-click puts this stack into an own slot. */
    protected boolean wants(Slot slot, ItemStack stack, Player player) {
        return slot.mayPlace(stack);
    }

    /** Adds to the slots that hold something already, or fills the empty ones. */
    private boolean fill(List<Slot> targets, ItemStack stack, boolean used) {
        boolean moved = false;
        for (Slot target : targets) {
            if (!stack.isEmpty() && target.hasItem() == used) moved |= moveItemStackTo(stack, target.index, target.index + 1, false);
        }
        return moved;
    }

    /** Whether the player's inventory has room for the whole stack. */
    protected boolean fits(ItemStack stack) {
        int room = 0;
        for (Slot slot : slots.subList(contentSlots, slots.size())) {
            ItemStack held = slot.getItem();
            if (held.isEmpty()) return true;
            if (ItemDataCompat.isSame(held, stack)) room += held.getMaxStackSize() - held.getCount();
        }
        return room >= stack.getCount();
    }
}
