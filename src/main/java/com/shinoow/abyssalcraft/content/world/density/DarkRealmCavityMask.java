package com.shinoow.abyssalcraft.content.world.density;


/** The caves of the Dark Realm, which are the same in every world: 1 where there is a cave, 0 elsewhere. */
public final class DarkRealmCavityMask {

    public static final long FIXED_SEED = 1_251_393_890L;

    private static final int MIN_Y = 30;
    private static final int MAX_Y = 157;

    private DarkRealmCavityMask() {}

    public static double at(int x, int y, int z) {
        if (y < MIN_Y || y > MAX_Y) return 0.0D;
        return DarkRealmNoise.INSTANCE.carves(x, y, z) ? 1.0D : 0.0D;
    }

    /** Exposed for deterministic validation without constructing a world. */
    public static boolean carves(int blockX, int blockY, int blockZ) {
        return DarkRealmNoise.INSTANCE.carves(blockX, blockY, blockZ);
    }
}
