package com.shinoow.abyssalcraft.core.energy;

import com.shinoow.abyssalcraft.platform.InteractionCompat;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/** Places a held energy item in the block it is used on. */
public final class EnergyItemInteractions {

    private EnergyItemInteractions() {}

    public static InteractionResult placeInEnergyBlock(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof EnergyItemHolder container)) {
            return InteractionResult.PASS;
        }
        int slot = context.getPlayer() != null && context.getPlayer().isShiftKeyDown() ? 1 : 0;
        if (!container.getItem(slot).isEmpty()) return InteractionResult.PASS;
        if (!context.getLevel().isClientSide()) {
            ItemStack held = context.getItemInHand();
            ItemStack placed = held.copyWithCount(1);
            container.setItem(slot, placed);
            Player player = context.getPlayer();
            if (player == null || !player.getAbilities().instabuild) {
                held.shrink(1);
            }
        }
        return InteractionCompat.success(context.getLevel());
    }
}