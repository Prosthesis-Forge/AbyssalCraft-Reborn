package com.shinoow.abyssalcraft.content.ritual;

import com.shinoow.abyssalcraft.core.machine.ACBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the offering of a ritual pedestal. */
public class RitualPedestalBlockEntity extends ACBlockEntity {

    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    public RitualPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(RitualBlocks.RITUAL_PEDESTAL_BE.get(), pos, state);
    }

    public ItemStack getOffering() {
        return items.get(0);
    }

    /** Takes the offering and leaves what remains of it, such as an empty bucket. */
    public void consumeOffering() {
        setOffering(MachineItemCompat.craftingRemainder(getOffering()));
    }

    /** Place {@code offering} on the pedestal (a single item). */
    public void setOffering(ItemStack offering) {
        items.set(0, offering);
        markUpdated();
    }

    @Override
    protected void onBroken(ServerLevel level) {
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), getOffering());
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putItems(items);
    }

    @Override
    protected void loadData(DataReader in) {
        in.getItems(items);
    }
}
