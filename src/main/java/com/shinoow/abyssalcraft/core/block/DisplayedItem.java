package com.shinoow.abyssalcraft.core.block;

import java.util.function.Consumer;

import com.shinoow.abyssalcraft.platform.InteractionCompat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** What a click does to a block that holds a single item. */
public final class DisplayedItem {

    private DisplayedItem() {}

    /**
     * Takes the item out, or puts one of the held items in. Sneaking players leave the block alone.
     *
     * @param stored what the block holds
     * @param store  makes the block hold something else
     */
    public static InteractionResult exchange(Player player, InteractionHand hand, ItemStack stored, Consumer<ItemStack> store) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || stored.isEmpty() && held.isEmpty()) return InteractionResult.PASS;
        if (!player.level().isClientSide()) {
            if (stored.isEmpty()) {
                store.accept(held.copyWithCount(1));
                if (!player.getAbilities().instabuild) held.shrink(1);
            } else {
                store.accept(ItemStack.EMPTY);
                give(player, stored);
            }
        }
        return InteractionCompat.success(player.level());
    }

    /** Gives a player an item, which drops if there is no room for it. */
    public static void give(Player player, ItemStack stack) {
        if (!player.addItem(stack)) player.drop(stack, false);
    }
}
