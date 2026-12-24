package com.shinoow.abyssalcraft.dev.validation.world;

import net.minecraft.server.level.ServerLevel;

/** Checks world generation: its terrain and speed. */
public final class WorldgenFinalMatrix {

    private WorldgenFinalMatrix() {}

    /**
     * Runs all checks in the real dimensions. Terrain that is correct but too slow is marked {@code _SLOW}: the
     * script that started the server fails the test for it once all other checks have run.
     */
    public static String executeServerMatrix(ServerLevel wasteland, ServerLevel dreadlands) {
        String awPerformance = WorldgenPerformanceSampler.sampleAbyssalWasteland(wasteland);
        String dlPerformance = WorldgenPerformanceSampler.sampleDreadlands(dreadlands);

        System.out.println(awPerformance);
        System.out.println(dlPerformance);

        boolean passed = !awPerformance.contains("_FAIL ") && !dlPerformance.contains("_FAIL ");
        String result = "RR_WORLD_SERVER_MATRIX_" + (passed ? "PASS" : "FAIL") + " checks=2";
        System.out.println(result);
        return result;
    }
}
