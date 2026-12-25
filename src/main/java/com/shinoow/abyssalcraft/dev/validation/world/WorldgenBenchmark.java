package com.shinoow.abyssalcraft.dev.validation.world;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

/**
 * Times the generation of a square of new chunks in a dimension, and hashes the bare terrain: a change that only makes it
 * faster leaves the hash as it is.
 */
public final class WorldgenBenchmark {

    /** Far from the chunks of the other checks. */
    private static final int CORNER = 96;
    private static final int SIDE = 16;
    private static final int WARMUP_CORNER = -160;
    private static final int WARMUP_SIDE = 10;
    /** The terrain is hashed in this many columns along each side, a prime number of blocks apart. */
    private static final int COLUMNS = 20;
    private static final int COLUMN_STEP = 37;

    private WorldgenBenchmark() {}

    public static void run(ServerLevel level) {
        String name = ACRef.of(level.dimension()).getPath();
        generate(level, WARMUP_CORNER, WARMUP_SIDE);
        long[] times = generate(level, CORNER, SIDE);
        double total = Arrays.stream(times).sum() / 1.0E6D;
        Arrays.sort(times);
        System.out.printf("RR_PERF_WORLD %s chunks=%d total=%.0fms mean=%.1fms p50=%.1fms p95=%.1fms max=%.1fms%n", name,
            times.length, total, total / times.length, at(times, 0.5D), at(times, 0.95D), at(times, 1.0D));
        hashTerrain(level, name);
    }

    /** The nanoseconds that each new chunk took, one after the other. */
    private static long[] generate(ServerLevel level, int corner, int side) {
        long[] times = new long[side * side];
        for (int index = 0; index < times.length; index++) {
            long start = System.nanoTime();
            level.getChunk(corner + index % side, corner + index / side);
            times[index] = System.nanoTime() - start;
        }
        return times;
    }

    private static double at(long[] sorted, double share) {
        return sorted[Math.min(sorted.length - 1, (int) (sorted.length * share))] / 1.0E6D;
    }

    /** Chunks are finished on several threads in any order, so only the noise under them is the same every time. */
    private static void hashTerrain(ServerLevel level, String name) {
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        long hash = 1L;
        long start = System.nanoTime();
        for (int index = 0; index < COLUMNS * COLUMNS; index++) {
            var column = generator.getBaseColumn(index % COLUMNS * COLUMN_STEP, index / COLUMNS * COLUMN_STEP, level, random);
            for (int y = LevelCompat.bottom(level); y < LevelCompat.top(level); y++) {
                // From 26.4 on there is no block yet where it is solid.
                BlockState state = column.getBlock(y);
                hash = 31L * hash + (state == null ? -1 : Block.getId(state));
            }
        }
        double micros = (System.nanoTime() - start) / 1.0E3D / (COLUMNS * COLUMNS);
        System.out.printf("RR_PERF_TERRAIN %s hash=%016x column=%.0fus%n", name, hash, micros);
    }
}
