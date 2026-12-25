package com.shinoow.abyssalcraft.platform.world;

import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.List;
import java.util.function.UnaryOperator;

/** Changes the biomes of land that already exists. */
public final class BiomeMutationCompat {

    /** Chooses among the cells of 4 x 4 blocks that share a biome, by their quart coordinates. */
    public interface Cells {
        boolean contains(int quartX, int quartZ);
    }

    private BiomeMutationCompat() {}

    /**
     * Changes the biomes of a chunk from bottom to top, and tells whether anything changed.
     *
     * @param mapping what becomes of a biome
     */
    public static boolean rewrite(ServerLevel level, LevelChunk chunk, Cells cells, UnaryOperator<ResourceKey<Biome>> mapping) {
        Registry<Biome> registry = RegistryCompat.registry(level, Registries.BIOME);
        boolean[] changed = {false};
        chunk.fillBiomesFromNoise((quartX, quartY, quartZ, sampler) -> {
            Holder<Biome> current = chunk.getNoiseBiome(quartX, quartY, quartZ);
            ResourceKey<Biome> key = current.unwrapKey().orElse(null);
            if (key == null || !cells.contains(quartX, quartZ)) return current;
            ResourceKey<Biome> target = mapping.apply(key);
            if (target == key) return current;
            changed[0] = true;
            return RegistryCompat.holder(registry, target);
        }, level.getChunkSource().randomState().sampler());
        if (changed[0]) {
            chunk./*? if >=26.1 {*//*markUnsaved()*//*?} else {*/setUnsaved(true)/*?}*/;
            level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
        }
        return changed[0];
    }

    public static boolean rewriteChunk(ServerLevel level, LevelChunk chunk, UnaryOperator<ResourceKey<Biome>> mapping) {
        return rewrite(level, chunk, (quartX, quartZ) -> true, mapping);
    }
}
