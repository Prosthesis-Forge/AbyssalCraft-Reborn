package com.shinoow.abyssalcraft.platform.world.content;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

//? if forge {
import net.minecraftforge.common.world.PieceBeardifierModifier;
//?} else {
/*import net.neoforged.neoforge.common.world.PieceBeardifierModifier;
*///?}

/**
 * A structure piece that says itself how the terrain closes up to it. It only works in a structure whose JSON has a
 * {@code terrain_adaptation}.
 */
public interface GroundedPiece extends PieceBeardifierModifier {

    /** How the terrain meets the piece. */
    enum Bedding {
        /** The terrain stays as it is. */
        NONE,
        /** The terrain rises or falls to the ground level of the piece. */
        GROUND,
        /** Rock covers the roof of the piece. */
        COVERED
    }

    Bedding bedding();

    /** How many layers of the piece lie below the surface. */
    int sunkenLayers();

    /** The space of the piece. */
    BoundingBox space();

    @Override
    default BoundingBox getBeardifierBox() {
        BoundingBox space = space();
        if (bedding() != Bedding.COVERED) return space;
        return new BoundingBox(space.minX(), space.maxY(), space.minZ(), space.maxX(), space.maxY(), space.maxZ());
    }

    @Override
    default TerrainAdjustment getTerrainAdjustment() {
        return switch (bedding()) {
            case NONE -> TerrainAdjustment.NONE;
            case GROUND -> TerrainAdjustment.BEARD_THIN;
            case COVERED -> TerrainAdjustment.BURY;
        };
    }

    @Override
    default int /*? if >=26.4 {*//*getBeardifierGroundLevelDelta*//*?} else {*/getGroundLevelDelta/*?}*/() {
        return bedding() == Bedding.GROUND ? sunkenLayers() : 0;
    }
}
