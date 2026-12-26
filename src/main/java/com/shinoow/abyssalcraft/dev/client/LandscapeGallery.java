package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.player.TeleportCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Comparator;
import java.util.List;

/** The land of every biome of the mod, seen from above the highest ground around. */
final class LandscapeGallery {

    private static final int TRAVEL = 500;
    private static final int SEARCH = 6400;
    private static final int STEP = 64;
    /** The camera stands above the highest ground in this distance, and looks down a little. */
    private static final int AROUND = 48;
    private static final int ABOVE = 14;
    private static final float PITCH = 20.0F;

    private LandscapeGallery() {}

    static List<Gallery.Picture> pictures() {
        MinecraftServer server = StructureGallery.prepare();
        return RegistryCompat.entries(RegistryCompat.registry(server.overworld(), Registries.BIOME))
            .filter(biome -> ACRef.of(biome.key()).getNamespace().equals(ModInfo.MOD_ID))
            .sorted(Comparator.comparing(biome -> ACRef.of(biome.key())))
            .map(biome -> new Gallery.Picture(ACRef.of(biome.key()).getPath(), TRAVEL,
                List.of(StructureGallery.onServer(player -> visit(server, player, biome)))))
            .toList();
    }

    private static void visit(MinecraftServer server, ServerPlayer player, Holder.Reference<Biome> biome) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream().noneMatch(biome::equals)) continue;
            var found = level.findClosestBiome3d(biome::equals, new BlockPos(0, 100, 0), SEARCH, STEP, STEP);
            if (found == null) continue;
            BlockPos place = found.getFirst();
            int ground = level.getSeaLevel();
            for (int x = -AROUND; x <= AROUND; x += AROUND) {
                for (int z = -AROUND; z <= AROUND; z += AROUND) {
                    level.getChunk(place.offset(x, 0, z));
                    ground = Math.max(ground, level.getHeight(Heightmap.Types.WORLD_SURFACE, place.getX() + x, place.getZ() + z));
                }
            }
            player.setYRot(35.0F);
            player.setXRot(PITCH);
            TeleportCompat.teleport(player, level, place.getX() + 0.5D, ground + ABOVE, place.getZ() + 0.5D);
            ModInfo.LOGGER.info("{} is at {} in {}", ACRef.of(biome.key()), place.toShortString(), ACRef.of(level.dimension()));
            return;
        }
        ModInfo.LOGGER.warn("No picture of {}", ACRef.of(biome.key()));
    }
}
