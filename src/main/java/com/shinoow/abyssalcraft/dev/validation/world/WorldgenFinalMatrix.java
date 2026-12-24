package com.shinoow.abyssalcraft.dev.validation.world;

import net.minecraft.server.level.ServerLevel;

/** Checks world generation: its terrain, speed and spawns. */
public final class WorldgenFinalMatrix {

    private WorldgenFinalMatrix() {}

    /**
     * Runs all checks in the real dimensions. Terrain that is correct but too slow is marked {@code _SLOW}: the
     * script that started the server fails the test for it once all other checks have run.
     */
    public static String executeServerMatrix(ServerLevel wasteland, ServerLevel dreadlands) {
        String awPerformance = WorldgenPerformanceSampler.sampleAbyssalWasteland(wasteland);
        String dlPerformance = WorldgenPerformanceSampler.sampleDreadlands(dreadlands);
        String awSpawns = EntitySpawnStatistics.sampleSpawnData(wasteland);
        String dlSpawns = EntitySpawnStatistics.sampleSpawnData(dreadlands);

        System.out.println(awPerformance);
        System.out.println(dlPerformance);
        System.out.println(awSpawns);
        System.out.println(dlSpawns);

        boolean passed = !awPerformance.contains("_FAIL ") && !dlPerformance.contains("_FAIL ")
            && awSpawns.contains("_OK ") && dlSpawns.contains("_OK ");
        String result = "RR_WORLD_SERVER_MATRIX_" + (passed ? "PASS" : "FAIL") + " checks=4";
        System.out.println(result);
        return result;
    }
}
