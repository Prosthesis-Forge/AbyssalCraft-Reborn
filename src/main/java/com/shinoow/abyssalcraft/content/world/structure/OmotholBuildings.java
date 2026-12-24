package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;

/**
 * The buildings on the islands of Omothol. They stand on solid ground and keep away from the temple of J'zahar. Every
 * second chunk may hold one, so that none can touch the next; the islands decide where there is room.
 */
public final class OmotholBuildings {

    /** How much the ground may rise or fall below a building; the terrain closes the rest. */
    private static final int TOLERANCE = 4;
    /** How often a house looks for a place, and how far from the middle of the chunk. */
    private static final int ATTEMPTS = 8;
    private static final int REACH = 6;
    /** The bare ground a tower needs on each side. */
    private static final int TOWER_MARGIN = 3;
    private static final String[] CITY = {"bar", "blacksmith", "church", "farm", "farmhouse", "house", "library"};

    private OmotholBuildings() {}

    static Optional<Structure.GenerationStub> findCity(StructureSite site) {
        String building = CITY[site.random().nextInt(CITY.length)];
        int sunkenLayers = switch (building) {
            case "bar" -> 4;
            case "farm" -> 1;
            default -> 0;
        };
        return find(site, "omothol/" + building, ATTEMPTS, 0, sunkenLayers, layout -> {});
    }

    static Optional<Structure.GenerationStub> findTemple(StructureSite site) {
        return find(site, "omothol/temple", 1, 0, 0, layout -> {});
    }

    static Optional<Structure.GenerationStub> findTower(StructureSite site) {
        return find(site, "omothol/tower_1", 1, TOWER_MARGIN, 0, layout -> layout.add("omothol/tower_2", -6, 33, -6));
    }

    static Optional<Structure.GenerationStub> findStorage(StructureSite site) {
        String crates = "omothol/crates_" + (site.random().nextInt(4) + 1);
        return find(site, "omothol/storage", 1, 0, 0, layout -> layout.add(crates, -4, 1, -5));
    }

    /** The house of the ritual, whose door stands at the altar. */
    public static void house(StructureLayout layout) {
        layout.add("ethaxium_house", -9, 0, -23);
    }

    private static Optional<Structure.GenerationStub> find(StructureSite site, String template, int attempts, int margin,
                                                           int sunkenLayers, Consumer<StructureLayout> more) {
        if (!ACConfig.generateOmotholStructures.get() || JzaharTemple.isNear(site.chunk())) return Optional.empty();
        Vec3i size = site.sizeOf(template);
        int halfWidth = size.getX() / 2;
        int halfLength = size.getZ() / 2;
        Rotation rotation = Rotation.getRandom(site.random());
        boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockPos ground = attempt == 0 ? site.middle() : site.nearMiddle(REACH);
            if (!site.isLevel(ground, (turned ? halfLength : halfWidth) + margin, (turned ? halfWidth : halfLength) + margin, TOLERANCE)) continue;
            return site.build(ground, rotation, layout -> {
                layout.add(template, -halfWidth, 1 - sunkenLayers, -halfLength, Bedding.GROUND, sunkenLayers);
                more.accept(layout);
            });
        }
        return Optional.empty();
    }
}
