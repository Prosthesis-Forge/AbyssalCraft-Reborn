package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/** The strongholds of the Abyssal Wasteland: vanilla ones with a {@link StructurePalette} and an altar hall. */
public final class AbyssalStronghold {

    private AbyssalStronghold() {}

    /** Builds the altar hall in the place of an end portal room, which has the same size and door. */
    public static boolean replacePortalRoom(StructurePiece room, WorldGenLevel level, StructureManager structures,
                                            ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk,
                                            BlockPos pivot) {
        if (StructurePalette.active() != StructurePalette.ABYSSAL_STRONGHOLD || room.getOrientation() == null) return false;
        BoundingBox space = room.getBoundingBox();
        // The door of the template is in the north, and the hall leads away from it.
        Rotation rotation = switch (room.getOrientation()) {
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            case WEST -> Rotation.CLOCKWISE_90;
            default -> Rotation.NONE;
        };
        BlockPos corner = switch (rotation) {
            case CLOCKWISE_180 -> new BlockPos(space.maxX(), space.minY(), space.maxZ());
            case COUNTERCLOCKWISE_90 -> new BlockPos(space.minX(), space.minY(), space.maxZ());
            case CLOCKWISE_90 -> new BlockPos(space.maxX(), space.minY(), space.minZ());
            case NONE -> new BlockPos(space.minX(), space.minY(), space.minZ());
        };
        new TemplatePiece(StructureCompat.templates(level.getLevel()), "abyssal_stronghold/altar_hall", rotation, corner, Bedding.NONE, 0)
            .postProcess(level, structures, generator, random, box, chunk, pivot);
        return true;
    }
}
