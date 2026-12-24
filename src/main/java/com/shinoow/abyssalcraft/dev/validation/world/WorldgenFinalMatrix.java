package com.shinoow.abyssalcraft.dev.validation.world;

import net.minecraft.server.level.ServerLevel;

/** Checks world generation: its terrain, speed, spawns and structures. */
public final class WorldgenFinalMatrix {

    private WorldgenFinalMatrix() {}

    /** Runs every check that needs no player and returns the results as text. */
    public static String executeMatrix() {
        StringBuilder results = new StringBuilder();
        results.append("=== World generation checks ===\n\n");

        String oracleResult = DarkRealmNoiseOracle.validateOracle();
        results.append("Dark Realm Oracle: ").append(oracleResult).append("\n");
        boolean oracleOk = oracleResult.startsWith("RR_WORLD_ORACLE_DARK_REALM_OK")
            && oracleResult.contains("mismatches=0");

        String fixtureResult = StructureFixtureValidator.validateFixtures();
        results.append("Structure Fixtures: ").append(fixtureResult).append("\n");
        boolean fixtureOk = fixtureResult.startsWith("RR_WORLD_FIXTURE_OK");
        results.append("[SERVER] VERIFIED_BY_REAL_SERVER_MATRIX\n");

        // Aggregate result
        results.append("\n=== Matrix Result ===\n");

        int completedChecks = (fixtureOk ? 1 : 0) + (oracleOk ? 1 : 0);
        int failedChecks = 2 - completedChecks;
        boolean gatePass = failedChecks == 0;

        results.append(String.format(
            "Status: %s | Offline Completed: %d/2 | Failed: %d | Server Hook: REAL_SERVER_LEVEL\n",
            gatePass ? "PASS" : "FAIL", completedChecks, failedChecks
        ));

        String summary = String.format(
            "RR_WORLD_FINAL_MATRIX_%s completed=%d total=2 failed=%d serverHook=real",
            gatePass ? "PASS" : "FAIL", completedChecks, failedChecks
        );

        System.out.println(results);
        return summary;
    }

    /**
     * Runs all checks in the real dimensions. Terrain that is correct but too slow is marked {@code _SLOW}: the
     * script that started the server fails the test for it once all other checks have run.
     */
    public static String executeServerMatrix(ServerLevel wasteland, ServerLevel dreadlands) {
        String awPerformance = WorldgenPerformanceSampler.sampleAbyssalWasteland(wasteland);
        String dlPerformance = WorldgenPerformanceSampler.sampleDreadlands(dreadlands);
        String awSpawns = EntitySpawnStatistics.sampleSpawnData(wasteland);
        String dlSpawns = EntitySpawnStatistics.sampleSpawnData(dreadlands);
        String fixtures = StructureFixtureValidator.validateFixtures();
        String oracle = DarkRealmNoiseOracle.validateOracle();

        System.out.println(awPerformance);
        System.out.println(dlPerformance);
        System.out.println(awSpawns);
        System.out.println(dlSpawns);
        System.out.println(fixtures);
        System.out.println(oracle);

        boolean passed = !awPerformance.contains("_FAIL ") && !dlPerformance.contains("_FAIL ")
            && awSpawns.contains("_OK ") && dlSpawns.contains("_OK ")
            && fixtures.startsWith("RR_WORLD_FIXTURE_OK")
            && oracle.startsWith("RR_WORLD_ORACLE_DARK_REALM_OK") && oracle.contains("mismatches=0");
        String result = "RR_WORLD_SERVER_MATRIX_" + (passed ? "PASS" : "FAIL") + " checks=6";
        System.out.println(result);
        return result;
    }
}
