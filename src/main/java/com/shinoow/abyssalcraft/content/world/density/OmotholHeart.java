package com.shinoow.abyssalcraft.content.world.density;

/** The place of J'zahar's temple in the middle of Omothol: 1 below its grounds, 0 far away from it. */
public final class OmotholHeart {

    private static final int MIDDLE_X = 12;
    private static final int MIDDLE_Z = 50;
    private static final double INNER = 85.0D;
    private static final double OUTER = 185.0D;

    private OmotholHeart() {}

    public static double at(int x, int y, int z) {
        double distance = Math.hypot(x - MIDDLE_X, z - MIDDLE_Z);
        if (distance <= INNER) return 1.0D;
        if (distance >= OUTER) return 0.0D;
        return 0.5D + 0.5D * Math.cos((distance - INNER) / (OUTER - INNER) * Math.PI);
    }
}
