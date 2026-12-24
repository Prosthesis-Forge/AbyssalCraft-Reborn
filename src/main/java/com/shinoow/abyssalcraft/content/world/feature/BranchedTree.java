package com.shinoow.abyssalcraft.content.world.feature;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

/**
 * A tree with a bare trunk, four roots, and branches that rise evenly to all sides.
 *
 * @param leaves grow on the branches; {@code null} for a dead tree
 * @param soils  the ground on which the tree stands, the first of them being what is left below the trunk
 */
public record BranchedTree(Block log, @Nullable Block leaves, List<Supplier<? extends Block>> soils,
                           int height, int extraHeight, int branches, int extraBranches, int reach) {

    private static final int UNIFORM_HEIGHT = 6;
    private static final int UNIFORM_BRANCHES = 6;

    public static BranchedTree dead() {
        return new BranchedTree(BaseBlocks.DEAD_TREE_LOG.get(), null,
            List.of(DecoBlocks.ABYSSAL_SAND, DecoBlocks.FUSED_ABYSSAL_SAND), 7, 3, 4, 4, 4);
    }

    public static BranchedTree darklandsOak() {
        return new BranchedTree(BaseBlocks.DARKLANDS_OAK_LOG.get(), BaseBlocks.DARKLANDS_OAK_LEAVES.get(),
            List.of(() -> Blocks.DIRT, DecoBlocks.DARKLANDS_GRASS, () -> Blocks.GRASS_BLOCK), 9, 3, 4, 8, 6);
    }

    public static BranchedTree dreadwood() {
        return new BranchedTree(BaseBlocks.DREADWOOD_LOG.get(), BaseBlocks.DREADWOOD_LEAVES.get(),
            List.of(DecoBlocks.DREADLANDS_DIRT, DecoBlocks.DREADLANDS_GRASS, BaseBlocks.DREADSTONE), 9, 3, 4, 8, 6);
    }

    public boolean place(LevelAccessor level, BlockPos origin, RandomSource random) {
        return place(level, origin, random, height + random.nextInt(extraHeight), branches + random.nextInt(extraBranches), 3);
    }

    /** The trees of a graveyard are all alike. */
    public boolean placeUniform(LevelAccessor level, BlockPos origin, RandomSource random) {
        return place(level, origin, random, UNIFORM_HEIGHT, UNIFORM_BRANCHES, 1);
    }

    private boolean place(LevelAccessor level, BlockPos origin, RandomSource random, int trunk, int branchCount, int rootHeight) {
        BlockState ground = level.getBlockState(origin.below());
        if (soils.stream().noneMatch(soil -> ground.is(soil.get())) || origin.getY() + trunk + 4 >= LevelCompat.top(level)) return false;

        set(level, origin.below(), soils.get(0).get().defaultBlockState());
        for (int y = 0; y < trunk; y++) set(level, origin.above(y), log(Direction.Axis.Y));
        if (leaves != null) set(level, origin.above(trunk), leaves.defaultBlockState());
        for (Direction side : Direction.Plane.HORIZONTAL) {
            int top = random.nextInt(rootHeight);
            for (int y = 0; y <= top; y++) {
                set(level, origin.relative(side).above(y), log(y == top ? side.getAxis() : Direction.Axis.Y));
            }
        }

        int crown = random.nextInt(3);
        int turn = 360 / branchCount;
        int angle = random.nextInt(turn);
        for (int branch = 0; branch < branchCount; branch++) {
            angle += turn;
            placeBranch(level, origin, trunk - random.nextFloat() * crown - 2.0D, Math.toRadians(angle));
        }
        return true;
    }

    private void placeBranch(LevelAccessor level, BlockPos origin, double start, double angle) {
        double x = Math.cos(angle);
        double z = Math.sin(angle);
        BlockState branch = log(Math.abs(x) >= Math.abs(z) ? Direction.Axis.X : Direction.Axis.Z);
        for (int distance = 1; distance <= reach; distance++) {
            BlockPos pos = origin.offset((int) (distance * x), (int) (start + distance * 0.5D), (int) (distance * z));
            set(level, pos, branch);
            if (leaves != null && level.isEmptyBlock(pos.above())) set(level, pos.above(), leaves.defaultBlockState());
        }
    }

    private BlockState log(Direction.Axis axis) {
        return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static void set(LevelAccessor level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }
}
