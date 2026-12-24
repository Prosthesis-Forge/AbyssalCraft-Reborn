package com.shinoow.abyssalcraft.content.building;

import com.shinoow.abyssalcraft.core.block.FacingShape;
import com.shinoow.abyssalcraft.platform.block.HorizontalBlockCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A decorative block that faces the player who places it: statues, murals and tombstones. */
public class DecoFacingBlock extends HorizontalBlockCompat {

    protected static final FacingShape STATUE = new FacingShape(4.0D, 0.0D, 4.0D, 12.0D, 16.0D, 12.0D);
    protected static final FacingShape TOMBSTONE = new FacingShape(1.6D, 0.0D, 4.8D, 14.4D, 16.0D, 11.2D);
    protected static final FacingShape MURAL = new FacingShape(0.0D, 0.0D, 12.8D, 16.0D, 16.0D, 16.0D);

    private final FacingShape shape;

    public DecoFacingBlock(Properties properties, FacingShape shape) {
        super(properties);
        this.shape = shape;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape.facing(state.getValue(FACING));
    }
}
