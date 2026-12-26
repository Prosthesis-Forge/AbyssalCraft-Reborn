package com.shinoow.abyssalcraft.platform.mixin.world;

import net.minecraft.world.level.levelgen.NoiseChunk;
import org.spongepowered.asm.mixin.Mixin;

//? if <26.4 {
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//?}

/**
 * Up to 26.1, a structure that asks for the height of one column makes the game work out every block of the cells around
 * it. Only the blocks of the column are needed, so the result stays the same. Later versions do this by themselves.
 */
@Mixin(NoiseChunk.class)
public abstract class ColumnHeightMixin {

    //? if <26.4 {
    /** Nothing but speed is lost if another mod changes this call as well. */
    @Redirect(method = "<init>", require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/levelgen/DensityFunctions;cacheAllInCell(Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"))
    private DensityFunction abyssalcraft$onlyTheColumn(DensityFunction density, int cells, RandomState random, int x, int z,
        NoiseSettings noise, DensityFunctions.BeardifierOrMarker beardifier, NoiseGeneratorSettings settings,
        Aquifer.FluidPicker liquids, Blender blender) {
        // A chunk is wider than one cell; only a column is asked for with a single one.
        return cells == 1 ? density : DensityFunctions.cacheAllInCell(density);
    }
    //?}
}
