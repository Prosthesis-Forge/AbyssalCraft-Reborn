package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.machine.InventoryEnergyBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.energy.EnergyItemHolder;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.energy.PEUtils;
import com.shinoow.abyssalcraft.core.menu.MenuValues;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Persistent two-slot storage behind all five energy-container variants. */
public class EnergyContainerBlockEntity extends InventoryEnergyBlockEntity
    implements EnergyItemHolder, TickingBlockEntity, MenuProvider {

    private static final float ITEM_TRANSFER_QUANTA = 20.0F;
    private final MenuValues values = new MenuValues(() -> (int) getContainedEnergy(), this::getMaxEnergy);

    public EnergyContainerBlockEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.ENERGY_CONTAINER_BE.get(), pos, state, 2, capacity(state));
    }

    @Override
    public void serverTick() {
        float received = PEUtils.transferFromItem(getItem(0), this, ITEM_TRANSFER_QUANTA);
        float sent = PEUtils.transferToItem(this, getItem(1), ITEM_TRANSFER_QUANTA);
        if (received > 0 || sent > 0) {
            setChanged();
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof IEnergyContainerItem;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.abyssalcraft.energy_container");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new EnergyContainerMenu(windowId, inventory, this, values);
    }

    private static int capacity(BlockState state) {
        return state.getBlock() instanceof EnergyContainerBlock container
            ? container.tier().containerCapacity()
            : 0;
    }
}
