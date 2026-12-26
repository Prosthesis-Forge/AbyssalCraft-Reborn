package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;
import java.util.function.Consumer;

/** What stands alone on the islands of Omothol, outside of the {@link OmotholCity}, and the house of the ritual. */
public final class OmotholBuildings {

    /** How much the ground may rise or fall below a building; the terrain closes the rest. */
    private static final int TOLERANCE = 4;
    /** How often a building looks for a place, and how far from the middle of the chunk. */
    private static final int ATTEMPTS = 4;
    private static final int REACH = 8;
    /** No building comes this close to the grounds of J'zahar. */
    private static final int DISTANCE = 32;

    /** How many layers of the crypt lie below the ground, and how much rock it takes. */
    private static final int CRYPT = 10;
    private static final int TEMPLE_HALF_WIDTH = 11;
    private static final int TEMPLE_HALF_LENGTH = 19;

    private static final int TOWER_HALF_WIDTH = 8;
    private static final int TOWER_MARGIN = 3;
    /** The height of every floor of a tower, and how far it reaches to every side. */
    private static final int FLOOR = 8;
    private static final int FLOOR_HALF_WIDTH = 6;
    private static final int TOP_HALF_WIDTH = 7;
    private static final int FLOOR_KINDS = 3;

    private static final int STORAGE_HALF_WIDTH = 9;
    private static final int STORAGE_HALF_LENGTH = 10;

    private OmotholBuildings() {}

    static Optional<Structure.GenerationStub> findTemple(StructureSite site) {
        return find(site, TEMPLE_HALF_WIDTH, TEMPLE_HALF_LENGTH, CRYPT, layout -> {
            layout.add("omothol/temple_back", -TEMPLE_HALF_WIDTH, 1 - CRYPT, -TEMPLE_HALF_LENGTH, Bedding.GROUND, CRYPT);
            layout.add("omothol/temple_front", -TEMPLE_HALF_WIDTH, 1 - OmotholCity.SUNKEN, 0, Bedding.GROUND, OmotholCity.SUNKEN);
        });
    }

    static Optional<Structure.GenerationStub> findTower(StructureSite site) {
        return find(site, TOWER_HALF_WIDTH + TOWER_MARGIN, TOWER_HALF_WIDTH + TOWER_MARGIN, 0, layout -> tower(layout, site.random()));
    }

    private static void tower(StructureLayout layout, RandomSource random) {
        layout.add("omothol/tower_base", -TOWER_HALF_WIDTH, 1 - OmotholCity.SUNKEN, -TOWER_HALF_WIDTH, Bedding.GROUND, OmotholCity.SUNKEN);
        int floors = 3 + random.nextInt(3);
        int kind = random.nextInt(FLOOR_KINDS);
        for (int floor = 1; floor <= floors; floor++) {
            layout.add("omothol/tower_floor_" + (1 + kind), -FLOOR_HALF_WIDTH, floor * FLOOR, -FLOOR_HALF_WIDTH);
            // Never the same room twice in a row.
            kind = (kind + 1 + random.nextInt(FLOOR_KINDS - 1)) % FLOOR_KINDS;
        }
        layout.add("omothol/tower_top_" + (random.nextInt(3) == 0 ? 2 : 1), -TOP_HALF_WIDTH, (floors + 1) * FLOOR, -TOP_HALF_WIDTH);
    }

    static Optional<Structure.GenerationStub> findStorage(StructureSite site) {
        String storage = "omothol/storage_" + (1 + site.random().nextInt(2));
        return find(site, STORAGE_HALF_WIDTH, STORAGE_HALF_LENGTH, 0, layout ->
            layout.add(storage, -STORAGE_HALF_WIDTH, 1 - OmotholCity.SUNKEN, -STORAGE_HALF_LENGTH, Bedding.GROUND, OmotholCity.SUNKEN));
    }

    /** The house of the ritual, whose gate stands at the altar. */
    public static void house(StructureLayout layout) {
        layout.add("ethaxium_house", -9, 0, -23);
    }

    /** @param depth how far down there must be rock below the back half of the building, 0 if it has no cellar */
    private static Optional<Structure.GenerationStub> find(StructureSite site, int halfWidth, int halfLength, int depth,
                                                           Consumer<StructureLayout> parts) {
        if (!ACConfig.generateOmotholStructures.get() || JzaharTemple.isNear(site.chunk(), DISTANCE)) return Optional.empty();
        Rotation rotation = Rotation.getRandom(site.random());
        boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos ground = site.nearMiddle(REACH);
            if (!site.isLevel(ground, turned ? halfLength : halfWidth, turned ? halfWidth : halfLength, TOLERANCE)) continue;
            BlockPos cellar = ground.offset(new BlockPos(0, 0, -halfLength / 2).rotate(rotation));
            if (depth == 0 || site.isRock(cellar.below(depth), cellar.below(TOLERANCE))) return site.build(ground, rotation, parts);
        }
        return Optional.empty();
    }
}
