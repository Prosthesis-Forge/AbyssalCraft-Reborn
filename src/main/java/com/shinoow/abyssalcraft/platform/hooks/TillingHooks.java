package com.shinoow.abyssalcraft.platform.hooks;

import com.shinoow.abyssalcraft.content.creature.PurgeHooks;
import com.shinoow.abyssalcraft.platform.EventBuses;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import net.minecraft.world.item.context.UseOnContext;

//? if >=26.4 {
/*import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
*///?} else {
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
//?}

//? if forge {
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.level.BlockEvent;
//?}

//? if neoforge && <26.4 {
/*import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;
*///?}

/** Hoes till the soil of the Dreadlands, and only wear off on purged land. From 26.4 on a block tag names what they till. */
final class TillingHooks {

    private TillingHooks() {}

    static void attach() {
        //? if >=26.4 {
        /*EventBuses.game().addListener((UseItemOnBlockEvent event) -> {
            UseOnContext context = event.getUseOnContext();
            if (event.getUsePhase() == UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK && context.getItemInHand().is(ItemTags.HOES)
                && context.getLevel().getBlockState(context.getClickedPos()).is(BlockTags.TURNS_INTO_FARMLAND) && isPurged(context)) {
                wearOff(context);
                event.cancelWithResult(InteractionResult.FAIL);
            }
        });
        *///?} else {
        EventBuses.game().addListener((BlockEvent.BlockToolModificationEvent event) -> {
            if (event./*? if forge {*/getToolAction() != ToolActions/*?} else {*//*getItemAbility() != ItemAbilities*//*?}*/.HOE_TILL) return;
            UseOnContext context = event.getContext();
            if (isPurged(context)) {
                if (!event.isSimulated()) wearOff(context);
                event.setCanceled(true);
            } else if (isDreadlandsSoil(event.getState()) && HoeItem.onlyIfAirAbove(context)) {
                event.setFinalState(Blocks.FARMLAND.defaultBlockState());
            }
        });
        //?}
    }

    private static boolean isPurged(UseOnContext context) {
        return PurgeHooks.isPurged(context.getLevel(), context.getClickedPos());
    }

    private static void wearOff(UseOnContext context) {
        if (context.getPlayer() == null || context.getLevel().isClientSide()) return;
        DurabilityCompat.damageHeld(context.getItemInHand(), 1, context.getPlayer(), context.getHand());
    }

    //? if <26.4 {
    private static boolean isDreadlandsSoil(BlockState state) {
        return state.is(DecoBlocks.DREADLANDS_DIRT.get()) || state.is(DecoBlocks.DREADLANDS_GRASS.get());
    }
    //?}
}
