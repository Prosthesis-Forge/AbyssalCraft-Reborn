package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.menu.MenuValues;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public final class EnergyDepositionerMenu extends EnergyStorageMenu {

    public EnergyDepositionerMenu(int windowId, Inventory inventory, Container storage, MenuValues values) {
        super(EnergyBlocks.ENERGY_DEPOSITIONER_MENU.get(), windowId, inventory, storage, values);
    }

    public EnergyDepositionerMenu(int windowId, Inventory inventory, FriendlyByteBuf ignored) {
        this(windowId, inventory, new SimpleContainer(2), new MenuValues(EnergyDepositionerBlockEntity.DATA_COUNT));
    }

    @Override
    protected Slot createInputSlot(Container container) {
        return new MenuSlot(SlotUse.INPUT, container, EnergyDepositionerBlockEntity.SLOT_TABLET, 44, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return EnergyDepositionerBlockEntity.accepts(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        };
    }

    @Override
    protected Slot createOutputSlot(Container container) {
        return new MenuSlot(SlotUse.RESULT, container, EnergyDepositionerBlockEntity.SLOT_EMPTIED, 116, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        };
    }

    public float progress() {
        return (float) value(EnergyDepositionerBlockEntity.DATA_PROCESSING) / EnergyDepositionerBlockEntity.PROCESS_DURATION;
    }

    public int tolerance() {
        return value(EnergyDepositionerBlockEntity.DATA_TOLERANCE);
    }

    public int collectorCount() {
        return value(EnergyDepositionerBlockEntity.DATA_COLLECTORS);
    }

    /** The kind of charm at work, if there is one. */
    @Nullable
    public AmplifierType activeAmplifier() {
        int amplifier = value(EnergyDepositionerBlockEntity.DATA_AMPLIFIER);
        return amplifier < 0 ? null : AmplifierType.values()[amplifier];
    }
}
