package com.shinoow.abyssalcraft.content.machine.statetransformer;

import com.shinoow.abyssalcraft.content.tablet.StoneTabletItem;
import com.shinoow.abyssalcraft.content.tablet.StoneTabletStorage;
import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.core.menu.MenuValues;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public final class StateTransformerMenu extends ContainerMenuBase {

    private final Container transformer;

    public StateTransformerMenu(MenuType<?> type, int windowId, Inventory playerInventory,
                                Container transformer, MenuValues values) {
        super(type, windowId, StateTransformerBlockEntity.SLOT_COUNT);
        checkContainerSize(transformer, StateTransformerBlockEntity.SLOT_COUNT);
        this.transformer = transformer;

        addSlot(new LockedProcessingSlot(transformer, StateTransformerBlockEntity.SLOT_TABLET, 8, 71) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !processing() && stack.getItem() instanceof StoneTabletItem
                    && !StoneTabletStorage.isCursed(stack);
            }
        });
        for (int row = 0; row < 7; row++) {
            for (int column = 0; column < 7; column++) {
                addSlot(new LockedProcessingSlot(transformer, column + row * 7 + 1,
                    44 + column * 18, 17 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !processing() && StateTransformerTransaction.isContentAllowed(stack);
                    }
                });
            }
        }
        addPlayerInventory(playerInventory, 156);
        show(values);
    }

    public StateTransformerMenu(int windowId, Inventory inventory, FriendlyByteBuf ignored) {
        this(StateTransformers.STATE_TRANSFORMER_MENU.get(), windowId, inventory,
            new SimpleContainer(StateTransformerBlockEntity.SLOT_COUNT),
            new MenuValues(StateTransformerBlockEntity.DATA_COUNT));
    }

    public boolean processing() {
        return processingTime() > 0;
    }

    public int processingTime() {
        return value(StateTransformerBlockEntity.DATA_PROCESSING);
    }

    public int mode() {
        return value(StateTransformerBlockEntity.DATA_MODE);
    }

    public float progress() {
        return Math.min(1.0F, (float) processingTime() / StateTransformerBlockEntity.PROCESS_DURATION);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < StateTransformerBlockEntity.MODE_INSERT || id > StateTransformerBlockEntity.MODE_EXTRACT
            || processing()) return false;
        return !(transformer instanceof StateTransformerBlockEntity blockEntity) || blockEntity.setMode(id);
    }

    @Override
    public boolean stillValid(Player player) {
        return transformer.stillValid(player);
    }

    private class LockedProcessingSlot extends MenuSlot {
        private LockedProcessingSlot(Container container, int slot, int x, int y) {
            super(SlotUse.INPUT, container, slot, x, y);
        }

        @Override
        public boolean mayPickup(Player player) {
            return !processing() && super.mayPickup(player);
        }
    }
}
