package com.shinoow.abyssalcraft.dev.validation.world;

import java.util.List;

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

import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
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
        new Place(ACDimensions.ABYSSAL_WASTELAND, "abyssal_ruins", 60),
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
        for (Place place : PLACES) check(server.getLevel(place.dimension()), place);
        System.out.println("RR_STRUCTURE_GENERATION_OK structures=" + PLACES.size());
    }

    private static void check(ServerLevel level, Place place) {
        Holder<Structure> structure = RegistryCompat.registry(level, Registries.STRUCTURE)
            .getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, ACRef.id(place.structure())));
        long started = System.nanoTime();
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure),
            BlockPos.ZERO, place.radius(), false);
        long locating = millisSince(started);
        require(found != null, place, "none in reach");
        require(locating <= LOCATE_LIMIT_MILLIS, place, "found after " + locating + " ms");

        ChunkPos chunk = new ChunkPos(found.getFirst());
        StructureStart start = level.getChunk(chunk.x, chunk.z).getStartForStructure(structure.value());
        require(start != null && start.isValid(), place, "no start in " + chunk);
        BoundingBox box = start.getBoundingBox();
        started = System.nanoTime();
        int chunks = 0;
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
            for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++, chunks++) level.getChunk(x, z);
        }
        System.out.printf("RR_STRUCTURE %s/%s pieces=%d box=%s locate=%dms generate=%dms chunks=%d%n",
            place.dimension().location().getPath(), place.structure(), start.getPieces().size(), box, locating, millisSince(started), chunks);

        require(count(level, box, Blocks.STRUCTURE_BLOCK) == 0, place, "markers are left");
        if (place.structure().equals("chagaroth_lair")) {
            require(count(level, box, StructureContent.SEALING_LOCK.get()) == 1, place, "not one lock");
            require(count(level, box, spawner(Encounter.CHAGAROTH)) == 1, place, "not one spawner of Cha'garoth");
        }
        if (place.structure().equals("jzahar_temple")) {
            require(level.getBlockState(JzaharTemple.ALTAR).is(RitualBlocks.RITUAL_ALTAR.get()), place, "no altar at " + JzaharTemple.ALTAR);
            require(count(level, box, spawner(Encounter.JZAHAR)) == 1, place, "not one spawner of J'zahar");
            require(count(level, box, spawner(Encounter.GATEKEEPER_MINION)) == 8, place, "not eight spawners of minions");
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

    private static void require(boolean condition, Place place, String problem) {
        if (!condition) {
            throw new IllegalStateException("RR_STRUCTURE_GENERATION_FAIL " + place.dimension().location() + " " + place.structure() + ": " + problem);
        }
    }
}
