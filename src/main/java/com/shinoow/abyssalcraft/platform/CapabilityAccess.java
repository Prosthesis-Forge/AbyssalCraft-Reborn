package com.shinoow.abyssalcraft.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

//? if forge {
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
//?} else {
/*import net.neoforged.neoforge.capabilities.Capabilities;
*///?}

//? if >=26.1 {
/*import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
*///?} else if >=1.21 {
/*import net.neoforged.neoforge.items.IItemHandler;
*///?}

/** Item access to block entities of any mod. */
public final class CapabilityAccess {

    private CapabilityAccess() {}

    /** The slots of an inventory, as one of its sides offers them. */
    public interface ItemView {

        int size();

        /** Puts a stack into a slot and returns what did not fit. */
        ItemStack insert(int slot, ItemStack stack, boolean simulate);

        /** Takes up to {@code amount} items out of a slot and returns them. */
        ItemStack extract(int slot, int amount, boolean simulate);

        /** Puts a stack into any slots and returns what did not fit. */
        default ItemStack insert(ItemStack stack, boolean simulate) {
            ItemStack rest = stack;
            for (int slot = 0; slot < size() && !rest.isEmpty(); slot++) rest = insert(slot, rest, simulate);
            return rest;
        }
    }

    /** The inventory of a block as one of its sides offers it, or null. */
    public static ItemView itemView(Level level, BlockPos pos, Direction side) {
        //? if forge {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return null;
        }
        IItemHandler handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
        return handler == null ? null : wrap(handler);
        //?} else if >=26.1 {
        /*ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, side);
        return handler == null ? null : wrap(handler);
        *///?} else {
        /*IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        return handler == null ? null : wrap(handler);
        *///?}
    }

    //? if >=26.1 {
    /*private static ItemView wrap(ResourceHandler<ItemResource> handler) {
        return new ItemView() {
            @Override
            public int size() {
                return handler.size();
            }

            @Override
            public ItemStack insert(int slot, ItemStack stack, boolean simulate) {
                if (stack.isEmpty()) return stack;
                try (Transaction transaction = Transaction.openRoot()) {
                    int moved = handler.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
                    if (!simulate) transaction.commit();
                    return stack.copyWithCount(stack.getCount() - moved);
                }
            }

            @Override
            public ItemStack extract(int slot, int amount, boolean simulate) {
                ItemResource resource = handler.getResource(slot);
                if (resource.isEmpty()) return ItemStack.EMPTY;
                try (Transaction transaction = Transaction.openRoot()) {
                    int moved = handler.extract(slot, resource, Math.min(amount, resource.getMaxStackSize()), transaction);
                    if (!simulate) transaction.commit();
                    return resource.toStack(moved);
                }
            }
        };
    }
    *///?} else {
    private static ItemView wrap(IItemHandler handler) {
        return new ItemView() {
            @Override public int size() { return handler.getSlots(); }
            @Override public ItemStack insert(int slot, ItemStack stack, boolean simulate) { return handler.insertItem(slot, stack, simulate); }
            @Override public ItemStack extract(int slot, int amount, boolean simulate) { return handler.extractItem(slot, amount, simulate); }
        };
    }
    //?}
}
