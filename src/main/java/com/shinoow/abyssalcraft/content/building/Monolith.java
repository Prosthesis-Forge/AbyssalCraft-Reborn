package com.shinoow.abyssalcraft.content.building;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/** The slab, three blocks wide and 7 to 12 high, that world generation raises and shoggoths build. */
public final class Monolith {

    private Monolith() {}

    public static void place(WorldGenLevel level, BlockPos origin, RandomSource random, BlockState state) {
        int height = 7 + random.nextInt(6);
        for (int y = 0; y < height; y++) {
            for (int dx = -1; dx <= 1; dx++) {
                level.setBlock(origin.offset(dx, y, 0), state, 2);
            }
        }
    }
}
