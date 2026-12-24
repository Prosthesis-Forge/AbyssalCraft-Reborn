package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;

/** The buildings on the islands of Omothol. They stand on solid ground and keep away from the temple of J'zahar. */
public final class OmotholBuildings {

    /** How much the ground may rise or fall below a building; the terrain closes the rest. */
    private static final int TOLERANCE = 4;
    private static final String[] CITY = {"bar", "blacksmith", "church", "farm", "farmhouse", "house", "library"};

    private OmotholBuildings() {}

    static Optional<Structure.GenerationStub> findCity(StructureSite site) {
        String building = CITY[site.random().nextInt(CITY.length)];
        int sunkenLayers = switch (building) {
            case "bar" -> 4;
            case "farm" -> 1;
            default -> 0;
        };
        return find(site, "omothol/" + building, sunkenLayers, layout -> {});
    }

    static Optional<Structure.GenerationStub> findTemple(StructureSite site) {
        return find(site, "omothol/temple", 0, layout -> {});
    }

    static Optional<Structure.GenerationStub> findTower(StructureSite site) {
        return find(site, "omothol/tower_1", 0, layout -> layout.add("omothol/tower_2", -6, 33, -6));
    }

    static Optional<Structure.GenerationStub> findStorage(StructureSite site) {
        String crates = "omothol/crates_" + (site.random().nextInt(4) + 1);
        return find(site, "omothol/storage", 0, layout -> layout.add(crates, -4, 1, -5));
    }

    /** The house of the ritual, whose door stands at the altar. */
    public static void house(StructureLayout layout) {
        layout.add("ethaxium_house", -9, 0, -23);
    }

    private static Optional<Structure.GenerationStub> find(StructureSite site, String template, int sunkenLayers,
                                                           Consumer<StructureLayout> more) {
        if (!ACConfig.generateOmotholStructures.get() || JzaharTemple.isNear(site.chunk())) return Optional.empty();
        Vec3i size = site.sizeOf(template);
        int halfWidth = size.getX() / 2;
        int halfLength = size.getZ() / 2;
        BlockPos ground = site.middle();
        if (!site.isLevel(ground, Math.max(halfWidth, halfLength), TOLERANCE)) return Optional.empty();
        return site.build(ground, Rotation.getRandom(site.random()), layout -> {
            layout.add(template, -halfWidth, 1 - sunkenLayers, -halfLength, Bedding.GROUND, sunkenLayers);
            more.accept(layout);
        });
    }
}
