package com.shinoow.abyssalcraft.platform.world;

import net.minecraft.world.level.LevelHeightAccessor;

/** The height limits of a level. */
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
}
