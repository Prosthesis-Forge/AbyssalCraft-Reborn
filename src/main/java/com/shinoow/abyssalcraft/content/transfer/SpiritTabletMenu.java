package com.shinoow.abyssalcraft.content.transfer;

import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

/** The filter of the spirit tablet in a hand. */
public final class SpiritTabletMenu extends ContainerMenuBase {

    private final Container filter;
    private final ItemStack tablet;
    private final DataSlot subtype = DataSlot.standalone();
    private final DataSlot components = DataSlot.standalone();

    public SpiritTabletMenu(int windowId, Inventory playerInventory, Container filter,
                            InteractionHand hand, ItemStack tablet) {
        super(TransferContent.SPIRIT_TABLET_MENU.get(), windowId, TransferRoute.Filter.SIZE);
        this.filter = filter;
        this.tablet = tablet;
        checkContainerSize(filter, TransferRoute.Filter.SIZE);
        subtype.set(SpiritTabletStorage.ignoreSubtypes(tablet) ? 1 : 0);
        components.set(SpiritTabletStorage.matchComponents(tablet) ? 1 : 0);
        for (int slot = 0; slot < TransferRoute.Filter.SIZE; slot++) {
            addSlot(new MenuSlot(SlotUse.STORAGE, filter, slot, 44 + slot * 18, 17) {
                @Override public boolean mayPlace(ItemStack stack) { return filter.canPlaceItem(getSlotIndex(), stack); }
            });
        }
        addPlayerInventory(playerInventory, 84, hand);
        addDataSlot(subtype);
        addDataSlot(components);
        filter.startOpen(playerInventory.player);
    }

    public SpiritTabletMenu(int windowId, Inventory playerInventory, FriendlyByteBuf data) {
        this(windowId, playerInventory, new SimpleContainer(TransferRoute.Filter.SIZE),
            data.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND,
            ItemStack.EMPTY);
    }

    public boolean ignoreSubtypes() { return subtype.get() != 0; }
    public boolean matchComponents() { return components.get() != 0; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id > 1 || !(tablet.getItem() instanceof SpiritTabletItem)) {
            return false;
        }
        if (id == 0) SpiritTabletStorage.toggleIgnoreSubtypes(tablet);
        else SpiritTabletStorage.toggleMatchComponents(tablet);
        subtype.set(SpiritTabletStorage.ignoreSubtypes(tablet) ? 1 : 0);
        components.set(SpiritTabletStorage.matchComponents(tablet) ? 1 : 0);
        return true;
    }

    @Override public boolean stillValid(Player player) { return filter.stillValid(player); }

    @Override
    public void removed(Player player) {
        super.removed(player);
        filter.stopOpen(player);
    }
}
