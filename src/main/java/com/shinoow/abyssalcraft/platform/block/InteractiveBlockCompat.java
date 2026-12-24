package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
//? if >=1.21 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A block that reacts to a right click. Up to 1.20 the game asks once for every click; since 1.21 it asks separately
 * for a held item and for an empty hand.
 */
@SuppressWarnings("deprecation")
public abstract class InteractiveBlockCompat extends Block {

    protected InteractiveBlockCompat(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //? if >=1.21 {
    /*@Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (skipsInteractionWhileSneaking() && player.isShiftKeyDown()) return InteractionResult.CONSUME;
        return onUse(state, level, pos, player);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (skipsInteractionWhileSneaking() && player.isShiftKeyDown()) return ItemInteractionResult.CONSUME;
        InteractionResult itemResult = onUseItem(stack, state, level, pos, player, hand);
        if (itemResult.consumesAction()) return ItemInteractionResult.sidedSuccess(level.isClientSide());
        if (!acceptsHeldItem()) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return onUseAcceptedItem(stack, state, level, pos, player, hand).consumesAction()
            ? ItemInteractionResult.sidedSuccess(level.isClientSide())
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    *///?} else {
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (skipsInteractionWhileSneaking() && player.isShiftKeyDown()) return InteractionResult.CONSUME;
        InteractionResult itemResult = onUseItem(player.getItemInHand(hand), state, level, pos, player, hand);
        if (itemResult.consumesAction()) return itemResult;
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) return onUse(state, level, pos, player);
        return acceptsHeldItem() ? onUseAcceptedItem(held, state, level, pos, player, hand) : InteractionResult.PASS;
    }
    //?}

    /** The reaction to an empty hand. */
    protected abstract InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player);

    /** What a held item does before the block reacts itself. */
    protected InteractionResult onUseItem(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    /** The reaction to a held item, for blocks that accept one. */
    protected InteractionResult onUseAcceptedItem(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                  Player player, InteractionHand hand) {
        return onUse(state, level, pos, player);
    }

    /** Whether the block also reacts to a held item. */
    protected boolean acceptsHeldItem() {
        return false;
    }

    /** Whether the block ignores a sneaking player. */
    public boolean skipsInteractionWhileSneaking() {
        return false;
    }

    /** What a click does to a block that shows one item. */
    public static DisplayedItemAction displayedItemAction(boolean hasStoredItem, boolean hasHeldItem) {
        if (hasStoredItem) return DisplayedItemAction.TAKE;
        return hasHeldItem ? DisplayedItemAction.STORE : DisplayedItemAction.NONE;
    }

    public enum DisplayedItemAction {
        TAKE,
        STORE,
        NONE
    }
}
