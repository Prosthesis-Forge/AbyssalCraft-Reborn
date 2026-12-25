package com.shinoow.abyssalcraft.content.plague;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.world.BiomeMutationCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;

import java.util.Set;

/** Spreads the dread plague to the 3 x 3 area of biomes around an infected creature. */
public final class DreadPlagueSpread {

    private static final int INTERVAL = 100;
    private static final Set<ResourceKey<Biome>> IMMUNE_BIOMES = Set.of(
        ACBiomes.DREADLANDS, ACBiomes.DREADLANDS_FOREST,
        ACBiomes.DREADLANDS_MOUNTAINS, ACBiomes.DREADLANDS_OCEAN,
        ACBiomes.PURGED);

    private DreadPlagueSpread() {}

    private static boolean canReplace(ResourceKey<Biome> biome) {
        return !IMMUNE_BIOMES.contains(biome);
    }

    /** A strong plague changes the land around its victim, and in hardcore mode a weak one does so too. */
    public static void tick(ServerLevel level, BlockPos center, int amplifier, int tickCount) {
        if (tickCount % INTERVAL != 0 || amplifier == 0 && !ACConfig.hardcoreMode.get() || ACConfig.no_dreadlands_spread.get()
            || level.dimension() == ACDimensions.DARK_REALM || level.dimension() == ACDimensions.OMOTHOL) return;
        BlockPos from = center.offset(-1, 0, -1);
        BlockPos to = center.offset(1, 0, 1);
        if (BlockPos.betweenClosedStream(from, to).noneMatch(pos ->
                level.getBiome(pos).unwrapKey().map(DreadPlagueSpread::canReplace).orElse(false))) return;
        BiomeMutationCompat.Cells cells = (x, z) -> x >= QuartPos.fromBlock(from.getX()) && x <= QuartPos.fromBlock(to.getX())
            && z >= QuartPos.fromBlock(from.getZ()) && z <= QuartPos.fromBlock(to.getZ());
        LevelCompat.chunksBetween(from, to).forEach(chunk ->
            BiomeMutationCompat.rewrite(level, level.getChunkAt(chunk.getWorldPosition()), cells,
                biome -> canReplace(biome) ? ACBiomes.DREADLANDS : biome));
    }
}
