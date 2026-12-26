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

    /** The first and last block of the grounds; the floor is the third layer of the templates. */
    private static final BoundingBox GROUNDS = new BoundingBox(-32, 50, 6, 40, 52, 97);
    private static final int FOUNDATION_AT_EDGE = 4;
    private static final int FOUNDATION_DEEPEST = 16;

    private JzaharTemple() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        return site.build(ORIGIN, Rotation.NONE, JzaharTemple::layout);
    }

    public static void layout(StructureLayout layout) {
        part(layout, "front_right", -36, -1);
        part(layout, "front_middle", -4, -1);
        part(layout, "front_left", 28, -1);
        part(layout, "middle_right", -36, 31);
        part(layout, "middle_middle", -4, 31);
        part(layout, "middle_left", 28, 31);
        part(layout, "back", -13, 63);
    }

    private static void part(StructureLayout layout, String name, int x, int z) {
        layout.add("jzahar_temple/" + name, x, -2, z, Bedding.GROUND, 3);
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
