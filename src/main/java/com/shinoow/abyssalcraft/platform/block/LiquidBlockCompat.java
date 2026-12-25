package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

//? if >=26.1 {
/*import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
*///?} else {
import net.minecraft.world.level.LevelAccessor;
//?}

/** A liquid that does something to what it touches. */
public abstract class LiquidBlockCompat extends LiquidBlock {

    protected LiquidBlockCompat(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    /** An entity is in the liquid, on both sides. */
    protected void onTouch(Level level, Entity entity) {}

    /** The block at one side of the liquid changed. Runs on the server. */
    protected void onNeighborChange(Level level, BlockPos pos, Direction side) {}

    //? if >=26.1 {
    /*@Override
    protected final void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                      InsideBlockEffectApplier effects, boolean precise) {
        onTouch(level, entity);
    }

    @Override
    protected final BlockState updateShape(BlockState state, LevelReader reader, ScheduledTickAccess ticks, BlockPos pos,
                                           Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (reader instanceof Level level && !level.isClientSide()) onNeighborChange(level, pos, side);
        return super.updateShape(state, reader, ticks, pos, side, neighborPos, neighbor, random);
    }
    *///?} else {
    @Override
    public final void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        onTouch(level, entity);
    }

    @Override
    public final BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor accessor,
                                        BlockPos pos, BlockPos neighborPos) {
        if (accessor instanceof Level level && !level.isClientSide()) onNeighborChange(level, pos, side);
        return super.updateShape(state, side, neighbor, accessor, pos, neighborPos);
    }
    //?}
}
