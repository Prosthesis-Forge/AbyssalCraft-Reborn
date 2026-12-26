package com.shinoow.abyssalcraft.platform.mixin.world;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the structures of the mod out of excluded dimensions. */
@Mixin(StructureStart.class)
public abstract class StructureStartMixin {

    @Shadow @Final private Structure structure;

    @Inject(method = "placeInChunk", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$keepOut(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                                    BoundingBox box, ChunkPos chunk, CallbackInfo callback) {
        ResourceLocation id = RegistryCompat.registry(level, Registries.STRUCTURE).getKey(structure);
        if (id == null || !id.getNamespace().equals(ModInfo.MOD_ID)) return;
        if (ComplexConfig.structureGenerationDimensionBlacklist().contains(ACRef.of(level.getLevel().dimension()))) callback.cancel();
    }
}
