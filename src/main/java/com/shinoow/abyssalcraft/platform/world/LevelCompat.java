package com.shinoow.abyssalcraft.platform.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;

/** The height limits and the chunks of a level. */
public final class LevelCompat {

    private LevelCompat() {}

    /** The lowest y that can hold a block. */
    public static int bottom(LevelHeightAccessor level) {
        return level.getMinBuildHeight();
    }

    /** The first y above the highest block. */
    public static int top(LevelHeightAccessor level) {
        return level.getMaxBuildHeight();
    }

    /** Whether the chunk of {@code pos} and its neighbours are loaded. If not, they load for the next seconds. */
    public static boolean requestChunks(ServerLevel level, BlockPos pos) {
        ServerChunkCache chunks = level.getChunkSource();
        ChunkPos center = new ChunkPos(pos);
        if (ChunkPos.rangeClosed(center, 1).allMatch(chunk -> chunks.getChunkNow(chunk.x, chunk.z) != null)) return true;
        chunks.addRegionTicket(TicketType.PORTAL, center, 3, pos.immutable());
        return false;
    }
}
