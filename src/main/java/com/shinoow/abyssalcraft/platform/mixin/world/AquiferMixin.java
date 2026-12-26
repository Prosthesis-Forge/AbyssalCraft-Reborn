package com.shinoow.abyssalcraft.platform.mixin.world;

import net.minecraft.world.level.levelgen.Aquifer;
import org.spongepowered.asm.mixin.Mixin;

//? if <26.1 {
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

/**
 * Up to 1.21.1, the game looks for underground lakes around every block of the sky as well, which takes a quarter of
 * the time of a new chunk. High enough above the ground there are none, so the result stays the same. Later versions
 * do this by themselves.
 */
@Mixin(Aquifer.NoiseBasedAquifer.class)
public abstract class AquiferMixin {

    //? if <26.1 {
    @Unique private static final int CELL_WIDTH = 16;
    @Unique private static final int CELL_HEIGHT = 12;
    /** Blocks this near to the lower side of a cell look at the cell before it. */
    @Unique private static final int CELL_BORDER = 5;
    @Unique private static final int QUART = 4;
    /** Lakes keep this far below the estimated surface or above it. */
    @Unique private static final int SURFACE_MARGIN = 8;
    /** A single column of blocks is over before it would pay to look for the highest ground. */
    @Unique private static final int COLUMN = 512;

    @Shadow @Final private NoiseChunk noiseChunk;
    @Shadow @Final private Aquifer.FluidPicker globalFluidPicker;
    @Shadow @Final protected int minGridX;
    @Shadow @Final protected int minGridZ;
    @Shadow @Final protected int gridSizeX;
    @Shadow @Final protected int gridSizeZ;
    @Shadow protected boolean shouldScheduleFluidUpdate;

    @Unique private int abyssalcraft$asked;
    /** For every place on the grid of cells, the highest block that is near enough to a cell which may hold a lake. */
    @Unique private int[] abyssalcraft$highest;

    @Inject(method = "computeSubstance", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$skipSky(DensityFunction.FunctionContext context, double density, CallbackInfoReturnable<BlockState> callback) {
        if (density > 0.0D) return;
        if (abyssalcraft$asked < COLUMN) {
            if (++abyssalcraft$asked < COLUMN) return;
            abyssalcraft$highest = abyssalcraft$findHighest();
        }
        int x = context.blockX();
        int y = context.blockY();
        int z = context.blockZ();
        int cellX = Math.floorDiv(x - CELL_BORDER, CELL_WIDTH) - minGridX;
        int cellZ = Math.floorDiv(z - CELL_BORDER, CELL_WIDTH) - minGridZ;
        if (y <= abyssalcraft$highest[cellX * gridSizeZ + cellZ]) return;
        shouldScheduleFluidUpdate = false;
        callback.setReturnValue(globalFluidPicker.computeFluid(x, y, z).at(y));
    }

    @Unique
    private int[] abyssalcraft$findHighest() {
        int[] cells = new int[gridSizeX * gridSizeZ];
        for (int x = 0; x < gridSizeX; x++) {
            for (int z = 0; z < gridSizeZ; z++) cells[x * gridSizeZ + z] = abyssalcraft$highestNear(minGridX + x, minGridZ + z);
        }
        // A block looks at the cell where it is and at the next one in both directions.
        int[] highest = new int[cells.length];
        for (int x = 0; x < gridSizeX; x++) {
            int nextX = Math.min(x + 1, gridSizeX - 1);
            for (int z = 0; z < gridSizeZ; z++) {
                int nextZ = Math.min(z + 1, gridSizeZ - 1);
                highest[x * gridSizeZ + z] = Math.max(
                    Math.max(cells[x * gridSizeZ + z], cells[x * gridSizeZ + nextZ]),
                    Math.max(cells[nextX * gridSizeZ + z], cells[nextX * gridSizeZ + nextZ]));
            }
        }
        return highest;
    }

    @Unique
    private int abyssalcraft$highestNear(int cellX, int cellZ) {
        int highest = Integer.MIN_VALUE;
        for (int x = 0; x < CELL_WIDTH; x += QUART) {
            for (int z = 0; z < CELL_WIDTH; z += QUART) {
                highest = Math.max(highest, noiseChunk.preliminarySurfaceLevel(cellX * CELL_WIDTH + x, cellZ * CELL_WIDTH + z));
            }
        }
        // Without any ground, the estimate is the largest number there is.
        if (highest > Integer.MAX_VALUE / 2) return Integer.MAX_VALUE;
        int cell = Math.floorDiv(highest + SURFACE_MARGIN + CELL_HEIGHT, CELL_HEIGHT) + 1;
        return cell * CELL_HEIGHT + CELL_HEIGHT - 2;
    }
    //?}
}
