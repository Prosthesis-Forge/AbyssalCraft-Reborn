package com.shinoow.abyssalcraft.content.world.feature;

import net.minecraft.util.RandomSource;

/** Smooth noise between -1 and 1 that makes the edges of trees, rocks and craters uneven. */
final class Grain {

    private final long salt;

    Grain(RandomSource random) {
        salt = random.nextLong();
    }

    double at(double x, double z) {
        int west = (int) Math.floor(x);
        int north = (int) Math.floor(z);
        double u = smooth(x - west);
        double v = smooth(z - north);
        return (corner(west, north) * (1.0D - u) + corner(west + 1, north) * u) * (1.0D - v)
            + (corner(west, north + 1) * (1.0D - u) + corner(west + 1, north + 1) * u) * v;
    }

    private static double smooth(double part) {
        return part * part * (3.0D - 2.0D * part);
    }

    private double corner(int x, int z) {
        long hash = salt ^ x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL;
        hash = (hash ^ hash >>> 32) * 0xD6E8FEB86659FD93L;
        return ((hash ^ hash >>> 32) & 0xFFFF) / 32767.5D - 1.0D;
    }
}
