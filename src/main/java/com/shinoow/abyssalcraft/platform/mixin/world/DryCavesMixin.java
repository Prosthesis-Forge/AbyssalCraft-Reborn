package com.shinoow.abyssalcraft.platform.mixin.world;

import com.shinoow.abyssalcraft.platform.world.content.DryCaves;
import net.minecraft.world.level.levelgen.Aquifer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

//? if >=26.4 {
/*import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?} else {
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

/** Gives the dimensions that ask for dry caves their own, simpler rule for liquids. */
//? if >=26.4 {
/*@Mixin(Aquifer.Config.class)
*///?} else {
@Mixin(NoiseChunk.class)
//?}
public abstract class DryCavesMixin {

    //? if >=26.4 {
    /*@Shadow @Final private DensityFunction fluidLevelFloodednessNoise;
    @Shadow @Final private DensityFunction surfaceLevel;

    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$dryCaves(DensitySamplerSet samplers, PositionalRandomFactory random, DensityVolume volume,
        Aquifer.FluidPicker liquids, CallbackInfoReturnable<Aquifer> callback) {
        if (!DryCaves.isWanted(fluidLevelFloodednessNoise)) return;
        var surface = samplers.get(surfaceLevel);
        var known = new Long2IntOpenHashMap();
        callback.setReturnValue(new DryCaves(liquids, (x, z) -> {
            int cornerX = QuartPos.toBlock(QuartPos.fromBlock(x));
            int cornerZ = QuartPos.toBlock(QuartPos.fromBlock(z));
            return known.computeIfAbsent(ChunkPos.pack(cornerX, cornerZ),
                corner -> Mth.floor(surface.sampleValue(cornerX, 0, cornerZ)));
        }, volume.minBlockY()));
    }
    *///?} else {
    @Mutable @Shadow @Final private Aquifer aquifer;

    @Shadow
    public abstract int preliminarySurfaceLevel(int x, int z);

    @Inject(method = "<init>", at = @At("RETURN"))
    private void abyssalcraft$dryCaves(int cells, RandomState random, int x, int z, NoiseSettings noise,
        DensityFunctions.BeardifierOrMarker beardifier, NoiseGeneratorSettings settings, Aquifer.FluidPicker liquids,
        Blender blender, CallbackInfo callback) {
        if (!settings.isAquifersEnabled() || !DryCaves.isWanted(settings.noiseRouter().fluidLevelFloodednessNoise())) return;
        aquifer = new DryCaves(liquids, this::preliminarySurfaceLevel, settings.noiseSettings().minY());
    }
    //?}
}
