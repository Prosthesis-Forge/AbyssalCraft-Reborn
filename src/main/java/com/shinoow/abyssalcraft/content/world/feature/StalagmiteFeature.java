package com.shinoow.abyssalcraft.content.world.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/** A tapering spire of the configured block. */
public final class StalagmiteFeature {

    private StalagmiteFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, BlockState state) {
        int height = 5 + random.nextInt(8);
        for (int y = 0; y < height; y++) {
            int radius = (int) Math.round((1.0 - (double) y / height) * 2.0);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius + radius) {
                        level.setBlock(origin.offset(dx, y, dz), state, 2);
                    }
                }
            }
        }
        return true;
    }
}
