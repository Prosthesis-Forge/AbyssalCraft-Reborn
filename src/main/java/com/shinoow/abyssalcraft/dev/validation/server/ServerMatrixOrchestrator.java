package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.dev.validation.ContentTests;
import com.shinoow.abyssalcraft.dev.validation.ResurrectionLiveFixture;
import com.shinoow.abyssalcraft.dev.validation.world.StructureGenerationFixture;
import com.shinoow.abyssalcraft.dev.validation.world.WorldgenBenchmark;
import com.shinoow.abyssalcraft.dev.validation.world.WorldgenFinalMatrix;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Checks the mod on a running server, then stops it. A failed check does not keep the others from running. With
 * {@code -Dabyssalcraft.rrServerMatrix.only=<name>,<name>} it runs these checks alone and forgets about the restart.
 */
public final class ServerMatrixOrchestrator {

    private static final String ENABLED = "abyssalcraft.rrServerMatrix";
    private static final String ONLY = "abyssalcraft.rrServerMatrix.only";

    private record Fixture(String name, Consumer<MinecraftServer> check) {}

    private static final List<Fixture> FIXTURES = List.of(
        new Fixture("terrain", server -> WorldgenFinalMatrix.executeServerMatrix(
            server.getLevel(ACDimensions.ABYSSAL_WASTELAND), server.getLevel(ACDimensions.DREADLANDS))),
        new Fixture("structures", StructureGenerationFixture::run),
        new Fixture("portals", PortalFixture::run),
        overworld("energy", EnergyFixture::run),
        new Fixture("altars", RitualAltarFormationFixture::run),
        new Fixture("spawning", NaturalSpawnFixture::run),
        new Fixture("data", ServerRuntimeDataFixture::run),
        new Fixture("structure_blocks", StructureBlockFixture::run),
        overworld("nature", NatureFixture::run),
        overworld("creatures", CreatureFixture::run),
        overworld("moves", MoveFixture::run),
        overworld("shoggoths", ShoggothFixture::run),
        overworld("bosses", BossFixture::run),
        overworld("conversions", ConversionFixture::run),
        overworld("trades", TradeFixture::run),
        overworld("progress", ProgressFixture::run),
        overworld("machines", MachineFixture::run),
        overworld("equipment", EquipmentFixture::run),
        overworld("food", FoodInteractionFixture::run),
        overworld("spells", SpellFixture::run),
        new Fixture("rituals", RitualFixture::run),
        overworld("transfer", TransferFixture::run),
        new Fixture("self_tests", server -> ContentTests.run(server.registryAccess())));

    /** They check nothing and take long, so they only run when they are asked for by name. */
    private static final List<Fixture> BENCHMARKS = List.of(
        world("overworld", Level.OVERWORLD),
        world("abyssal_wasteland", ACDimensions.ABYSSAL_WASTELAND),
        world("dreadlands", ACDimensions.DREADLANDS),
        world("omothol", ACDimensions.OMOTHOL),
        world("dark_realm", ACDimensions.DARK_REALM),
        overworld("perf_blocks", TickBenchmark::blocks),
        overworld("perf_creatures", TickBenchmark::creatures));

    /** Where most checks in the overworld build and spawn what they need. */
    private static final BlockPos PLACE = new BlockPos(360, 0, 328);

    private ServerMatrixOrchestrator() {}

    private static Fixture world(String name, ResourceKey<Level> dimension) {
        return new Fixture("perf_" + name, server -> WorldgenBenchmark.run(server.getLevel(dimension)));
    }

    /** A check at the usual place. Entities can only be found there once the chunks around it are loaded. */
    private static Fixture overworld(String name, Consumer<ServerLevel> check) {
        return new Fixture(name, server -> {
            ServerLevel level = server.overworld();
            LevelCompat.loadChunks(level, PLACE, 2);
            check.accept(level);
        });
    }

    public static void run(MinecraftServer server) {
        if (!Boolean.getBoolean(ENABLED)) return;
        String only = System.getProperty(ONLY, "");
        if (only.isEmpty()) runWithRestart(server);
        else runFixtures(server, Set.of(only.split(",")));
        server.halt(false);
    }

    private static void runWithRestart(MinecraftServer server) {
        ServerMatrixState state = ServerMatrixState.get(server.overworld());
        boolean restarted = state.phase() == 1;
        runFixtures(server, Set.of());
        ResurrectionLiveFixture.Result resurrection = ResurrectionLiveFixture.run(server);
        ResurrectionLiveFixture.Result expected = restarted
            ? ResurrectionLiveFixture.Result.COMPLETE : ResurrectionLiveFixture.Result.PENDING_RESTART;
        if (resurrection != expected) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL resurrection is " + resurrection);
        state.setPhase(restarted ? 0 : 1);
        server.saveEverything(true, true, true);
        System.out.println(restarted ? "RR_SERVER_MATRIX_OK fixtures=" + FIXTURES.size()
            : "RR_SERVER_MATRIX_PENDING phase=new_world restart=automatic");
    }

    /** @param only the names of the checks to run, or nothing for all */
    private static void runFixtures(MinecraftServer server, Set<String> only) {
        List<Fixture> chosen = only.isEmpty() ? FIXTURES
            : Stream.concat(FIXTURES.stream(), BENCHMARKS.stream()).filter(fixture -> only.contains(fixture.name())).toList();
        if (chosen.size() < only.size()) throw new IllegalArgumentException("Unknown check in " + only);
        List<RuntimeException> failures = new ArrayList<>();
        for (Fixture fixture : chosen) {
            try {
                fixture.check().accept(server);
            } catch (RuntimeException failure) {
                System.out.println("RR_FIXTURE_FAIL " + fixture.name() + ": " + failure.getMessage());
                failures.add(failure);
            }
        }
        if (failures.isEmpty()) {
            System.out.println("RR_FIXTURES_OK " + chosen.size());
            return;
        }
        IllegalStateException all = new IllegalStateException("RR_SERVER_MATRIX_FAIL " + failures.size() + " of " + chosen.size() + " checks");
        failures.forEach(all::addSuppressed);
        throw all;
    }
}
