package com.shinoow.abyssalcraft.content.machine.bag;

import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The contents of the crystal bag in a hand. */
public final class CrystalBagMenu extends ContainerMenuBase {

    private static final int COLUMNS = 9;

    private final Container bag;

    public CrystalBagMenu(int windowId, Inventory inventory, Container bag, InteractionHand hand) {
        super(CrystalBagItems.MENU.get(), windowId, bag.getContainerSize());
        this.bag = bag;
        for (int slot = 0; slot < contentSlots; slot++) {
            addSlot(new MenuSlot(SlotUse.STORAGE, bag, slot, 8 + slot % COLUMNS * 18, 18 + slot / COLUMNS * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CrystalBagStorage.isCrystal(stack);
                }
            });
        }
        addPlayerInventory(inventory, 18 + rows() * 18 + 14, hand);
        bag.startOpen(inventory.player);
    }

    /** The menu of the client, which the server fills. */
    public CrystalBagMenu(int windowId, Inventory inventory, FriendlyByteBuf data) {
        this(windowId, inventory, new SimpleContainer(Math.max(1, data.readVarInt())),
            data.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    public int rows() {
        return (contentSlots + COLUMNS - 1) / COLUMNS;
    }

    @Override
    public boolean stillValid(Player player) {
        return bag.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        bag.stopOpen(player);
    }
}
