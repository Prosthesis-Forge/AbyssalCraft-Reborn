package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.core.config.ConfigContractSelfTest;
import com.shinoow.abyssalcraft.dev.validation.EntityBehaviorSelfTest;
import com.shinoow.abyssalcraft.dev.validation.MachineSelfTest;
import com.shinoow.abyssalcraft.dev.validation.NetworkSelfTest;
import com.shinoow.abyssalcraft.dev.validation.KnowledgeSystemSelfTest;
import com.shinoow.abyssalcraft.dev.validation.PortalSelfTest;
import com.shinoow.abyssalcraft.dev.validation.ResurrectionLiveFixture;
import com.shinoow.abyssalcraft.dev.validation.RitualManifestSelfTest;
import com.shinoow.abyssalcraft.dev.validation.SpellManifestSelfTest;
import com.shinoow.abyssalcraft.dev.validation.world.StructureFixtureValidator;
import com.shinoow.abyssalcraft.dev.validation.world.ShoggothLairLocateFixture;
import com.shinoow.abyssalcraft.dev.validation.world.WorldgenFinalMatrix;
import com.shinoow.abyssalcraft.core.world.ACDimensions;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/** Single property-gated, restart-aware orchestration for RR-SERVER/T11.2. */
public final class ServerMatrixOrchestrator {

    public static final String ENABLE_PROPERTY = "abyssalcraft.rrServerMatrix";
    public static final String RITUAL_ALTAR_FIXTURE_PROPERTY = "abyssalcraft.ritualAltarFixture";
    public static final String DEITY_STATUE_FIXTURE_PROPERTY = "abyssalcraft.deityStatueFixture";

    private ServerMatrixOrchestrator() {}

    public static void run(MinecraftServer server) {
        if (Boolean.getBoolean(DEITY_STATUE_FIXTURE_PROPERTY)) {
            DeityStatuePEFixture.run(server.overworld());
            System.out.println("RR_DEITY_STATUE_MATRIX_OK statues=7 deityMappings=7 amplifiers=14");
            server.halt(false);
            return;
        }
        if (Boolean.getBoolean(RITUAL_ALTAR_FIXTURE_PROPERTY)) {
            runRitualAltarFixtures(server);
            System.out.println("RR_RITUAL_ALTAR_MATRIX_OK dimensions=5 materials=5 formations=7"
                + " pedestals=56 crossChunk=ok surroundingBlocks=ignored");
            server.halt(false);
            return;
        }
        if (!Boolean.getBoolean(ENABLE_PROPERTY)) return;

        ServerLevel overworld = requireLevel(server.overworld(), "minecraft:overworld");
        ServerMatrixState state = ServerMatrixState.get(overworld);
        int phase = state.phase();
        require(phase == 0 || phase == 1, "invalid persistent phase=" + phase);

        runPermanentFixtures(server);
        ResurrectionLiveFixture.Result resurrection = ResurrectionLiveFixture.run(server);
        if (phase == 0) {
            require(resurrection == ResurrectionLiveFixture.Result.PENDING_RESTART,
                "resurrection fixture did not request restart");
            state.setPhase(1);
            server.saveEverything(true, true, true);
            System.out.println("RR_SERVER_MATRIX_PENDING phase=new_world restart=automatic");
            server.halt(false);
            return;
        }

        require(resurrection == ResurrectionLiveFixture.Result.COMPLETE,
            "resurrection fixture did not complete after restart");
        state.setPhase(0);
        server.saveEverything(true, true, true);
        System.out.println("RR_SERVER_MATRIX_OK phases=2 structures="
            + StructureFixtureValidator.totalStructureCoverage()
            + " entityLoot=69 resolvedLoot=97 network=24 config=145 knowledge=401 restart=ok");
        server.halt(false);
    }

    private static void runPermanentFixtures(MinecraftServer server) {
        ServerLevel wasteland = requireLevel(server.getLevel(ACDimensions.ABYSSAL_WASTELAND),
            "abyssalcraft:abyssal_wasteland");
        ServerLevel dreadlands = requireLevel(server.getLevel(ACDimensions.DREADLANDS),
            "abyssalcraft:dreadlands");
        require(WorldgenFinalMatrix.executeServerMatrix(wasteland, dreadlands)
            .startsWith("RR_WORLD_SERVER_MATRIX_PASS"), "world fixture failed");
        ShoggothLairLocateFixture.run(server.overworld());
        DeityStatuePEFixture.run(server.overworld());
        runRitualAltarFixtures(server);
        require(StructureFixtureValidator.legacyTemplateCount() == 37
            && StructureFixtureValidator.totalStructureCoverage() >= 37,
            "structure coverage is below the 37-structure contract");
        EntityBehaviorSelfTest.run();
        NaturalSpawnServerFixture.run(server);
        ServerRuntimeDataFixture.run(server);
        FoodInteractionFixture.run(server.overworld());
        MachineSelfTest.run(server.registryAccess());
        RitualManifestSelfTest.run();
        SpellManifestSelfTest.run();
        PortalSelfTest.run();
        NetworkSelfTest.run();
        ConfigContractSelfTest.run();
        KnowledgeSystemSelfTest.run(server.registryAccess());
        require(KnowledgeSystemSelfTest.manifestPageCount() == 401,
            "knowledge manifest is not 401 pages");
    }

    private static void runRitualAltarFixtures(MinecraftServer server) {
        RitualAltarFormationFixture.run(server.overworld());
        RitualAltarFormationFixture.runAbyssalWasteland(requireLevel(
            server.getLevel(ACDimensions.ABYSSAL_WASTELAND), "abyssalcraft:abyssal_wasteland"));
        RitualAltarFormationFixture.runDreadlands(requireLevel(
            server.getLevel(ACDimensions.DREADLANDS), "abyssalcraft:dreadlands"));
        RitualAltarFormationFixture.runOmothol(requireLevel(
            server.getLevel(ACDimensions.OMOTHOL), "abyssalcraft:omothol"));
        RitualAltarFormationFixture.runDarkRealm(requireLevel(
            server.getLevel(ACDimensions.DARK_REALM), "abyssalcraft:dark_realm"));
    }

    private static ServerLevel requireLevel(ServerLevel level, String id) {
        if (level == null) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL missing level " + id);
        return level;
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL " + reason);
    }
}