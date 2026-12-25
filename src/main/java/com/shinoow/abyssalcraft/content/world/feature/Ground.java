package com.shinoow.abyssalcraft.content.world.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** What features ask of the rock and soil around them. */
final class Ground {

    private Ground() {}

    /** Whether something can stand on a block. */
    static boolean carries(WorldGenLevel level, BlockPos pos) {
        return isFirm(level, pos, Direction.UP);
    }

    /** Whether there is room for rock: air, a liquid or a plant. */
    static boolean isOpen(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /**
     * The open block next to the ground in the same column, or {@code null} if it is more than {@code reach} away.
     *
     * @param down where the ground is: below, or above for something that hangs
     */
    @Nullable
    static BlockPos settle(WorldGenLevel level, BlockPos pos, Direction down, int reach) {
        for (int distance = 0; distance <= reach; distance++) {
            for (int side = -1; side <= 1; side += 2) {
                BlockPos open = pos.relative(down, distance * side);
                if (isOpen(level, open) && isFirm(level, open.relative(down), down.getOpposite())) return open;
            }
        }
        return null;
    }

    /** Places a block where there is room for it. */
    static void fill(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (isOpen(level, pos)) set(level, pos, state);
    }

    static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    private static boolean isFirm(WorldGenLevel level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        return state.isFaceSturdy(level, pos, side) && state.getFluidState().isEmpty();
    }
}
