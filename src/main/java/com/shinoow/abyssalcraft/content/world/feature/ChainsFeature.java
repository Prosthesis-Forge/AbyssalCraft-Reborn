package com.shinoow.abyssalcraft.content.world.feature;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * The great chains of the Abyssal Wasteland. When the sea left, parts of its floor rose after it; a chain holds each of
 * them. Where the chain broke, it lies beside its anchor, and nothing is left above.
 */
public final class ChainsFeature {

    /** Every link is a ring of this length. */
    private static final int LINK = 3;
    private static final int PLINTH = 4;
    /** A broken chain ends this far from its anchor; further out the level is not ready yet. */
    private static final int REACH = 12;
    /** Room above the rock at the end of a chain. */
    private static final int HEADROOM = 12;

    private final WorldGenLevel level;
    private final RandomSource random;
    private final Grain grain;

    private ChainsFeature(WorldGenLevel level, RandomSource random) {
        this.level = level;
        this.random = random;
        this.grain = new Grain(random);
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!Ground.carries(level, origin.below())) return false;
        new ChainsFeature(level, random).build(origin);
        return true;
    }

    private void build(BlockPos origin) {
        anchor(origin);
        BlockPos start = origin.above(2);
        if (random.nextInt(3) == 0) {
            int standing = 1 + random.nextInt(3);
            chain(start, standing);
            fallen(origin, 5 + random.nextInt(4));
            return;
        }
        int links = 10 + random.nextInt(16);
        links = Math.min(links, (LevelCompat.top(level) - HEADROOM - start.getY()) / LINK);
        chain(start, links);
        rock(start.above(links * LINK));
    }

    /** A stepped plinth of old bricks. It reaches down to the ground on a slope. */
    private void anchor(BlockPos origin) {
        for (int x = -PLINTH; x <= PLINTH; x++) {
            for (int z = -PLINTH; z <= PLINTH; z++) {
                int edge = Math.max(Math.abs(x), Math.abs(z));
                boolean corner = Math.abs(x) == PLINTH && Math.abs(z) == PLINTH;
                if (corner || edge == PLINTH && random.nextInt(4) == 0) continue;
                for (int y = -1; y >= -PLINTH; y--) Ground.fill(level, origin.offset(x, y, z), BaseBlocks.ABYSSAL_COBBLESTONE.get().defaultBlockState());
                if (edge == PLINTH) step(origin.offset(x, 0, z), x, z);
                else Ground.set(level, origin.offset(x, 0, z), brick());
                if (edge == PLINTH - 1 && !(Math.abs(x) == edge && Math.abs(z) == edge)) step(origin.offset(x, 1, z), x, z);
                else if (edge < PLINTH) Ground.set(level, origin.offset(x, 1, z), edge == 0 ? state(BaseBlocks.CHISELED_ABYSSAL_STONE_BRICK) : brick());
            }
        }
    }

    /** A stair that leads up to the middle. */
    private void step(BlockPos pos, int x, int z) {
        Direction inward = Math.abs(x) >= Math.abs(z) ? (x > 0 ? Direction.WEST : Direction.EAST) : z > 0 ? Direction.NORTH : Direction.SOUTH;
        Ground.set(level, pos, state(BaseBlocks.ABYSSAL_STONE_BRICK_STAIRS).setValue(StairBlock.FACING, inward));
    }

    private void chain(BlockPos start, int links) {
        for (int link = 0; link < links; link++) {
            Direction side = link % 2 == 0 ? Direction.SOUTH : Direction.EAST;
            ring(start.above(link * LINK), Direction.UP, side);
        }
        Ground.set(level, start.above(links * LINK), iron());
    }

    /** The rest of a broken chain, which winds away over the ground. */
    private void fallen(BlockPos origin, int links) {
        double angle = random.nextDouble() * 2.0D * Math.PI;
        double x = origin.getX() + Math.cos(angle) * (PLINTH + 2);
        double z = origin.getZ() + Math.sin(angle) * (PLINTH + 2);
        for (int link = 0; link < links; link++) {
            Direction along = Direction.fromYRot(Math.toDegrees(angle) - 90.0D);
            BlockPos pos = Ground.settle(level, BlockPos.containing(x, origin.getY(), z), Direction.DOWN, 6);
            if (pos == null || Math.abs(pos.getX() - origin.getX()) > REACH || Math.abs(pos.getZ() - origin.getZ()) > REACH) return;
            // Every other link stands on its edge, half in the sand.
            if (link % 2 == 0) ring(pos, along, along.getClockWise());
            else ring(pos, along, Direction.UP);
            x += along.getStepX() * LINK;
            z += along.getStepZ() * LINK;
            angle += (random.nextDouble() - 0.5D) * 1.2D;
        }
    }

    /** One link: a ring that is open in the middle. */
    private void ring(BlockPos start, Direction along, Direction side) {
        Ground.set(level, start, iron());
        for (int step = 1; step < LINK; step++) {
            BlockPos middle = start.relative(along, step);
            Ground.set(level, middle.relative(side), iron());
            Ground.set(level, middle.relative(side.getOpposite()), iron());
        }
    }

    /** A piece of the sea floor, flat above and pointed below, that hangs on the upper end of the chain. */
    private void rock(BlockPos end) {
        double size = 4.5D + random.nextDouble() * 4.0D;
        int reach = (int) Math.ceil(size) + 2;
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                double inside = 1.0D - Math.hypot(x, z) / size + grain.at(x * 0.45D, z * 0.45D) * 0.3D;
                if (inside <= 0.0D) continue;
                int top = 3 + (int) Math.round(grain.at(x * 0.2D + 20.0D, z * 0.2D) * 1.4D);
                int bottom = top - 1 - (int) Math.round(Math.pow(inside, 0.8D) * size * 1.2D + Math.max(0.0D, grain.at(x * 0.8D, z * 0.8D + 40.0D)) * 3.0D);
                for (int y = bottom; y <= top; y++) {
                    Supplier<? extends Block> block = y == top ? DecoBlocks.FUSED_ABYSSAL_SAND
                        : grain.at(y * 0.5D, 70.0D) > 0.4D ? BaseBlocks.CORALIUM_STONE : BaseBlocks.ABYSSAL_STONE;
                    Ground.fill(level, end.offset(x, y, z), state(block));
                }
                BlockState thistle = state(DecoBlocks.LUMINOUS_THISTLE);
                BlockPos above = end.offset(x, top + 1, z);
                if (random.nextInt(14) == 0 && thistle.canSurvive(level, above)) Ground.fill(level, above, thistle);
            }
        }
    }

    private BlockState brick() {
        return state(random.nextInt(4) == 0 ? BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK : BaseBlocks.ABYSSAL_STONE_BRICK);
    }

    private BlockState iron() {
        return state(random.nextInt(9) == 0 ? BaseBlocks.CORALIUM_STONE_BRICK : BaseBlocks.CORALIUM_COBBLESTONE);
    }

    private static BlockState state(Supplier<? extends Block> block) {
        return block.get().defaultBlockState();
    }
}
