package com.shinoow.abyssalcraft.platform.world;

import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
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
        UnaryOperator<Holder<Biome>> change = current -> {
            ResourceKey<Biome> key = current.unwrapKey().orElse(null);
            ResourceKey<Biome> target = key == null ? null : mapping.apply(key);
            if (target == key) return current;
            changed[0] = true;
            return RegistryCompat.holder(registry, target);
        };
        //? if >=26.4 {
        /*chunk.fillBiomes((x, y, z) -> {
            Holder<Biome> current = chunk.getBiome(x, y, z);
            return cells.contains(QuartPos.fromBlock(x), QuartPos.fromBlock(z)) ? change.apply(current) : current;
        });
        *///?} else {
        chunk.fillBiomesFromNoise((quartX, quartY, quartZ, sampler) -> {
            Holder<Biome> current = chunk.getNoiseBiome(quartX, quartY, quartZ);
            return cells.contains(quartX, quartZ) ? change.apply(current) : current;
        }, level.getChunkSource().randomState().sampler());
        //?}
        if (changed[0]) {
            chunk./*? if >=26.1 {*//*markUnsaved()*//*?} else {*/setUnsaved(true)/*?}*/;
            level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
        }
        return changed[0];
    }

    /** The biome the chunk stores for a place. {@code Level.getBiome} blurs the borders between biomes. */
    public static Holder<Biome> stored(LevelChunk chunk, BlockPos pos) {
        //? if >=26.4 {
        /*return chunk.getBiome(pos);
        *///?} else {
        return chunk.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()));
        //?}
    }

    public static boolean rewriteChunk(ServerLevel level, LevelChunk chunk, UnaryOperator<ResourceKey<Biome>> mapping) {
        return rewrite(level, chunk, (quartX, quartZ) -> true, mapping);
    }
}
