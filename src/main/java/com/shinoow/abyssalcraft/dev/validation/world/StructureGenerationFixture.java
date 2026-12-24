package com.shinoow.abyssalcraft.dev.validation.world;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import com.shinoow.abyssalcraft.content.ritual.RitualAltarFormation;
import com.shinoow.abyssalcraft.content.world.structure.Encounter;
import com.shinoow.abyssalcraft.content.world.structure.JzaharTemple;
import com.shinoow.abyssalcraft.content.world.structure.StructureContent;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;

/** Finds every structure in its dimension, generates it whole, and checks what stands there. */
public final class StructureGenerationFixture {

    private static final long LOCATE_LIMIT_MILLIS = 5_000L;

    /** Where a structure is looked for; the radius counts the steps of its placement. */
    private record Place(ResourceKey<Level> dimension, String structure, int radius) {}

    private static final List<Place> PLACES = List.of(
        new Place(Level.OVERWORLD, "graveyard", 100),
        new Place(Level.OVERWORLD, "dark_shrine", 100),
        new Place(Level.OVERWORLD, "shoggoth_lair", 100),
        new Place(Level.OVERWORLD, "shoggoth_lair_river", 100),
        new Place(ACDimensions.ABYSSAL_WASTELAND, "abyssal_ruins", 20),
        new Place(ACDimensions.ABYSSAL_WASTELAND, "dimension_graveyard", 30),
        new Place(ACDimensions.ABYSSAL_WASTELAND, "abyssal_stronghold", 100),
        new Place(ACDimensions.DREADLANDS, "dimension_graveyard", 30),
        new Place(ACDimensions.DREADLANDS, "dreadlands_mineshaft", 60),
        new Place(ACDimensions.DREADLANDS, "chagaroth_lair", 30),
        new Place(ACDimensions.OMOTHOL, "omothol_city", 50),
        new Place(ACDimensions.OMOTHOL, "omothol_temple", 50),
        new Place(ACDimensions.OMOTHOL, "omothol_tower", 50),
        new Place(ACDimensions.OMOTHOL, "omothol_storage", 50),
        new Place(ACDimensions.OMOTHOL, "jzahar_temple", 100),
        new Place(ACDimensions.DARK_REALM, "darklands_ruins", 60),
        new Place(ACDimensions.DARK_REALM, "shoggoth_lair", 100));

    private StructureGenerationFixture() {}

    public static void run(MinecraftServer server) {
        List<String> problems = new ArrayList<>();
        for (Place place : PLACES) check(server.getLevel(place.dimension()), place, problems);
        if (!problems.isEmpty()) {
            throw new IllegalStateException("RR_STRUCTURE_GENERATION_FAIL\n  " + String.join("\n  ", problems));
        }
        System.out.println("RR_STRUCTURE_GENERATION_OK structures=" + PLACES.size());
    }

    private static void check(ServerLevel level, Place place, List<String> problems) {
        Consumer<String> report = problem -> problems.add(place.dimension().location().getPath() + "/" + place.structure() + ": " + problem);
        Holder<Structure> structure = RegistryCompat.registry(level, Registries.STRUCTURE)
            .getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, ACRef.id(place.structure())));
        long started = System.nanoTime();
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure),
            BlockPos.ZERO, place.radius(), false);
        long locating = millisSince(started);
        if (found == null) {
            report.accept("none in reach after " + locating + " ms");
            return;
        }
        if (locating > LOCATE_LIMIT_MILLIS) report.accept("found after " + locating + " ms");

        ChunkPos chunk = new ChunkPos(found.getFirst());
        StructureStart start = level.getChunk(chunk.x, chunk.z).getStartForStructure(structure.value());
        if (start == null || !start.isValid()) {
            report.accept("no start in " + chunk);
            return;
        }
        BoundingBox box = start.getBoundingBox();
        started = System.nanoTime();
        int chunks = 0;
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
            for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++, chunks++) level.getChunk(x, z);
        }
        System.out.printf("RR_STRUCTURE %s/%s pieces=%d box=%s locate=%dms generate=%dms chunks=%d%n",
            place.dimension().location().getPath(), place.structure(), start.getPieces().size(), box, locating, millisSince(started), chunks);

        if (count(level, box, Blocks.STRUCTURE_BLOCK) != 0) report.accept("markers are left");
        if (place.structure().equals("chagaroth_lair")) {
            if (count(level, box, StructureContent.SEALING_LOCK.get()) != 1) report.accept("not one lock");
            if (count(level, box, spawner(Encounter.CHAGAROTH)) != 1) report.accept("not one spawner of Cha'garoth");
        }
        if (place.structure().equals("jzahar_temple")) {
            if (!RitualAltarFormation.canCreate(level, JzaharTemple.ALTAR, 3)) report.accept("no altar at " + JzaharTemple.ALTAR);
            if (count(level, box, spawner(Encounter.JZAHAR)) != 1) report.accept("not one spawner of J'zahar");
            if (count(level, box, spawner(Encounter.GATEKEEPER_MINION)) != 8) report.accept("not eight spawners of minions");
        }
    }

    private static Block spawner(Encounter encounter) {
        return StructureContent.ENCOUNTER_SPAWNERS.get(encounter).get();
    }

    private static int count(ServerLevel level, BoundingBox box, Block block) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (level.getBlockState(pos).is(block)) count++;
        }
        return count;
    }

    private static long millisSince(long started) {
        return (System.nanoTime() - started) / 1_000_000L;
    }
}
