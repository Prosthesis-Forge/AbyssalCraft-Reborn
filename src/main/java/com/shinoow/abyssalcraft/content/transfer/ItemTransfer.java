package com.shinoow.abyssalcraft.content.transfer;

import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.platform.CapabilityAccess;
import com.shinoow.abyssalcraft.platform.CapabilityAccess.ItemView;

/** Moves filtered items along the routes of a host. */
public final class ItemTransfer {

    private ItemTransfer() {}

    /** Move up to {@code maxAmount} filtered items from {@code from} into {@code to}; returns moved count. */
    public static int move(ItemView from, ItemView to, int maxAmount, Predicate<ItemStack> filter) {
        if (from == null || to == null || maxAmount <= 0) {
            return 0;
        }
        int moved = 0;
        for (int slot = 0; slot < from.size() && moved < maxAmount; slot++) {
            ItemStack inSlot = from.getStackInSlot(slot);
            if (inSlot.isEmpty() || (filter != null && !filter.test(inSlot))) {
                continue;
            }
            int want = Math.min(maxAmount - moved, inSlot.getCount());
            ItemStack simulated = from.extract(slot, want, true);
            if (simulated.isEmpty()) {
                continue;
            }
            int accepted = simulated.getCount() - insertAll(to, simulated, true).getCount();
            if (accepted <= 0) {
                continue;
            }
            ItemStack extracted = from.extract(slot, accepted, false);
            if (extracted.isEmpty()) {
                continue;
            }
            ItemStack leftover = insertAll(to, extracted, false);
            if (!leftover.isEmpty()) {
                from.insert(slot, leftover, false); // safety: return the unaccepted remainder
            }
            moved += extracted.getCount() - leftover.getCount();
        }
        return moved;
    }

    /** Insert {@code stack} across all slots of {@code to}; returns the leftover that did not fit. */
    private static ItemStack insertAll(ItemView to, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack;
        for (int slot = 0; slot < to.size() && !remaining.isEmpty(); slot++) {
            remaining = to.insert(slot, remaining, simulate);
        }
        return remaining;
    }

    /** Convenience: resolve both inventories via item-handler capability and move between them. */
    public static int transfer(Level level, BlockPos fromPos, Direction fromSide, BlockPos toPos, Direction toSide,
                               int maxAmount, Predicate<ItemStack> filter) {
        return move(CapabilityAccess.itemView(level, fromPos, fromSide),
            CapabilityAccess.itemView(level, toPos, toSide), maxAmount, filter);
    }

    /** Run every configuration of a running host once (each origin -> destination); returns items moved. */
    public static int run(Level level, ItemTransferHost host) {
        if (!host.isTransferRunning()) {
            return 0;
        }
        int total = 0;
        for (ItemTransferConfiguration config : host.getTransferConfigurations()) {
            if (!config.isValid()) {
                continue;
            }
            total += transfer(level, config.origin(), config.exitSide(), config.destination(), config.entrySide(),
                host.transferRate(), config.asFilter());
        }
        return total;
    }
}
