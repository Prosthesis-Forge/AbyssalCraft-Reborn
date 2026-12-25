package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * The way from a building on the ground down to its rooms: a head that stands on the ground, flights that are all alike,
 * and a foot with doors. Two kinds of flights take turns.
 *
 * @param folder     where its templates are
 * @param footHeight how many layers the foot has
 * @param footRadius how far the foot reaches to every side
 * @param radius     how far a flight reaches to every side
 */
record Shaft(String folder, int footHeight, int footRadius, int radius) {

    /** Every flight has this many layers, and so many layers of the head lie in the ground. */
    private static final int FLIGHT = 8;

    /** How many flights it takes at least until the floor of the foot is not above {@code highest}. */
    int flights(BlockPos ground, int highest) {
        return Math.max(1, Math.floorDiv(ground.getY() - FLIGHT - footHeight - highest, FLIGHT) + 1);
    }

    /** Begins a plan at the foot of the shaft, and keeps its rooms away from the flights above. */
    void start(RoomPlan plan, BlockPos ground, int flights) {
        BlockPos foot = foot(ground, flights);
        plan.reserve(new BoundingBox(foot.getX() - radius, foot.getY() + footHeight, foot.getZ() - radius,
            foot.getX() + radius, ground.getY(), foot.getZ() + radius));
        plan.start(folder + "shaft_foot", foot.offset(-footRadius, 0, -footRadius), Rotation.NONE);
    }

    /** Adds everything above the foot. The origin of the layout is the ground. */
    void build(StructureLayout layout, StructureSite site, int flights) {
        for (int flight = 1; flight <= flights; flight++) {
            layout.add(folder + "shaft_" + (2 - flight % 2), -radius, 1 - (2 + flights - flight) * FLIGHT, -radius, Bedding.COVERED, 0);
        }
        Vec3i head = site.sizeOf(folder + "shaft_head");
        layout.add(folder + "shaft_head", -head.getX() / 2, 1 - FLIGHT, -head.getZ() / 2, Bedding.GROUND, FLIGHT);
    }

    /** The middle of the lowest layer of the foot. */
    BlockPos foot(BlockPos ground, int flights) {
        return ground.below(FLIGHT - 1 + flights * FLIGHT + footHeight);
    }
}
