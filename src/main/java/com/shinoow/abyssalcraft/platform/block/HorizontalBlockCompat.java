package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

//? if >=1.21 {
/*import com.mojang.serialization.MapCodec;
*///?}

/** A block that faces the player who places it. */
public abstract class HorizontalBlockCompat extends HorizontalDirectionalBlock {

    protected HorizontalBlockCompat(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /** Called when a player is about to break the block, before anything drops. */
    protected void beforeBreaking(Level level, BlockPos pos, BlockState state, Player player) {}

    //? if >=1.21 {
    /*@Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        beforeBreaking(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return MapCodec.unit(this);
    }
    *///?} else {
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        beforeBreaking(level, pos, state, player);
        super.playerWillDestroy(level, pos, state, player);
    }
    //?}
}
