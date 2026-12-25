package com.shinoow.abyssalcraft.content.world.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;

/** The dead trees of the Abyssal Wasteland. */
public final class DeadTreeFeature {

    /** Lower than this, a tree would stand in a lake of coralium. */
    private static final int LOWEST = 55;

    private DeadTreeFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin) {
        return origin.getY() >= LOWEST && BranchedTree.dead().place(level, origin, random);
    }
}
