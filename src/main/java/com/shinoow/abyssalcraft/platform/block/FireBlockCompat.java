package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Fire that reacts to a right click. */
public abstract class FireBlockCompat extends FireBlock {

    protected FireBlockCompat(Properties properties) {
        super(properties);
    }

    protected abstract InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand);

    //? if >=1.21 {
    /*@Override
    protected final InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                     BlockHitResult hit) {
        return onUse(level, pos, player, InteractionHand.MAIN_HAND);
    }
    *///?} else {
    @Override
    public final InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                       BlockHitResult hit) {
        return onUse(level, pos, player, hand);
    }
    //?}
}
