package com.shinoow.abyssalcraft.platform.world.content;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Aquifer;

import java.util.function.IntBinaryOperator;

//? if >=26.4 {
/*import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
*///?} else {
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.DensityFunction;
//?}

/**
 * The liquids of a dimension whose caves are never flooded: lakes in the open, dry caves below them, and pools at the
 * very bottom. Nothing has to be searched for around a block, which takes the game a third of the noise.
 */
public final class DryCaves implements Aquifer {

    /** The data give this for {@code fluid_level_floodedness} to ask for dry caves. No noise ever gets this low. */
    private static final double NEVER_FLOODED = -3.0D;
    /** The estimated surface already lies some blocks inside the ground. */
    private static final int BELOW_SURFACE = 4;
    /** The caves are full of liquid up to this height above the bottom of the dimension. */
    private static final int POOLS = 24;

    private final FluidPicker liquids;
    private final IntBinaryOperator surface;
    private final int pools;
    private boolean falls;

    /** @param surface the estimated height of the ground at x and z */
    public DryCaves(FluidPicker liquids, IntBinaryOperator surface, int bottom) {
        this.liquids = liquids;
        this.surface = surface;
        this.pools = bottom + POOLS;
    }

    public static boolean isWanted(DensityFunction floodedness) {
        return floodedness./*? if >=26.4 {*//*range().max()*//*?} else {*/maxValue()/*?}*/ <= NEVER_FLOODED;
    }

    //? if >=26.4 {
    /*@Override
    public BlockState computeSubstance(int x, int y, int z, double density) {
        return density > 0.0D ? NoiseColumn.SOLID : open(x, y, z, NoiseColumn.AIR);
    }
    *///?} else {
    @Override
    public BlockState computeSubstance(DensityFunction.FunctionContext context, double density) {
        return density > 0.0D ? null : open(context.blockX(), context.blockY(), context.blockZ(), Blocks.AIR.defaultBlockState());
    }
    //?}

    private BlockState open(int x, int y, int z, BlockState air) {
        falls = false;
        BlockState liquid = liquids.computeFluid(x, y, z).at(y);
        if (liquid.isAir() || y < pools) return liquid;
        int lowest = surface.applyAsInt(x, z) - BELOW_SURFACE;
        if (y < lowest) return air;
        // The bottom of a lake is only open where a cave has broken into it.
        falls = y == lowest;
        return liquid;
    }

    @Override
    public boolean shouldScheduleFluidUpdate() {
        return falls;
    }
}
