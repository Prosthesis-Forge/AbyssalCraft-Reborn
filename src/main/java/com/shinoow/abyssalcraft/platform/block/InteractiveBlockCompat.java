package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

//? if >=1.21 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}

/** A block that reacts to a right click, whatever the hand holds. */
@SuppressWarnings("deprecation")
public abstract class InteractiveBlockCompat extends Block {

    protected InteractiveBlockCompat(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** A right click with one hand, on both sides. {@code PASS} leaves it to the held item and then to the other hand. */
    protected abstract InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand);

    //? if >=1.21 {
    /*@Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = onUse(state, level, pos, player, hand);
        return result.consumesAction() ? ItemInteractionResult.sidedSuccess(level.isClientSide())
            : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }
    *///?} else {
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return onUse(state, level, pos, player, hand);
    }
    //?}
}
