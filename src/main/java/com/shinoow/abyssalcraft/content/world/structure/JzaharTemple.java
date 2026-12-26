package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;

/** The temple of J'zahar. There is one, always at the same place near the middle of Omothol. */
public final class JzaharTemple {

    public static final BlockPos ORIGIN = new BlockPos(4, 52, 7);
    /** The middle of the altar in the last hall, at which a ritual calls J'zahar back. */
    public static final BlockPos ALTAR = new BlockPos(4, 54, 85);

    /** The lowest layers, from the bottom of the templates to the pavement of the court. */
    private static final BoundingBox GROUNDS = new BoundingBox(-39, 47, -16, 47, 49, 104);
    private static final int SUNKEN = 3;
    /** From the pavement of the court up to the floor of the temple. */
    private static final int STEPS = 3;
    private static final int FOUNDATION_AT_EDGE = 4;
    private static final int FOUNDATION_DEEPEST = 16;

    private JzaharTemple() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        return site.build(ORIGIN, Rotation.NONE, JzaharTemple::layout);
    }

    public static void layout(StructureLayout layout) {
        part(layout, "stairs_west", -43, 19);
        part(layout, "library_west", -43, 41);
        part(layout, "portal", -20, -23);
        part(layout, "nave", -20, 9);
        part(layout, "choir", -20, 41);
        part(layout, "last_hall", -19, 73);
        part(layout, "tower_east", 12, -23);
        part(layout, "wing_east", 12, 9);
        part(layout, "library_east", 12, 41);
        part(layout, "last_hall_east", 12, 73);
    }

    /** The parts meet at the borders of chunks, so that no chunk has to go through more of them than it holds. */
    private static void part(StructureLayout layout, String name, int x, int z) {
        layout.add("jzahar_temple/" + name, x, 1 - SUNKEN - STEPS, z, Bedding.GROUND, SUNKEN);
    }

    /** Whether a chunk is this close to the temple. */
    static boolean isNear(ChunkPos chunk, int distance) {
        return GROUNDS.inflatedBy(distance).intersects(chunk.getMinBlockX(), chunk.getMinBlockZ(), chunk.getMaxBlockX(), chunk.getMaxBlockZ());
    }

    /** Puts rock below the floor where no island carries it, thinner towards the edge. */
    static void buildFoundation(WorldGenLevel level, BoundingBox box) {
        BlockState rock = BaseBlocks.OMOTHOL_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(box.minX(), GROUNDS.minX()); x <= Math.min(box.maxX(), GROUNDS.maxX()); x++) {
            for (int z = Math.max(box.minZ(), GROUNDS.minZ()); z <= Math.min(box.maxZ(), GROUNDS.maxZ()); z++) {
                if (level.isEmptyBlock(pos.set(x, GROUNDS.maxY(), z))) continue;
                int edge = Math.min(Math.min(x - GROUNDS.minX(), GROUNDS.maxX() - x), Math.min(z - GROUNDS.minZ(), GROUNDS.maxZ() - z));
                int depth = Math.min(FOUNDATION_AT_EDGE + edge, FOUNDATION_DEEPEST);
                for (int y = GROUNDS.maxY() - 1; y >= GROUNDS.maxY() - depth; y--) {
                    if (level.isEmptyBlock(pos.setY(y))) level.setBlock(pos, rock, 2);
                }
            }
        }
    }
}
