package com.shinoow.abyssalcraft.content.creature.block;

import com.shinoow.abyssalcraft.platform.block.HorizontalBlockCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Minimal directional host for the four collectible Depths Ghoul heads. */
public final class GhoulHeadBlock extends HorizontalBlockCompat {

    private static final VoxelShape SHAPE = box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D);

    public GhoulHeadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
