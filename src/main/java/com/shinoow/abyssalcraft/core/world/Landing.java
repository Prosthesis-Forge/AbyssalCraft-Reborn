package com.shinoow.abyssalcraft.core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

import com.shinoow.abyssalcraft.platform.world.LevelCompat;

/** Finds firm ground for travellers from another dimension, or lays a platform where there is none. */
final class Landing {

    /** With the neighbouring columns, this stays within the next chunk. */
    private static final int RANGE = 15;
    /** Room for a traveller who stands on an anchor. */
    private static final int HEADROOM = 3;
    private static final int PLATFORM_RADIUS = 2;
    /** The height of a platform over nothing. */
    private static final int VOID_HEIGHT = 64;
    /** Keeps clear of the bedrock at the floor and the roof. */
    private static final int MARGIN = 5;

    private final ServerLevel level;
    private final int bottom;
    private final int top;

    private Landing(ServerLevel level) {
        this.level = level;
        bottom = LevelCompat.bottom(level) + MARGIN;
        top = LevelCompat.bottom(level) + level.dimensionType().logicalHeight() - MARGIN;
    }

    /** Where to stand near {@code target}: the nearest open place, or else the nearest gap. */
    static BlockPos find(ServerLevel level, BlockPos target) {
        Landing landing = new Landing(level);
        BlockPos gap = null;
        for (BlockPos column : BlockPos.spiralAround(target, RANGE, Direction.EAST, Direction.SOUTH)) {
            BlockPos ground = landing.ground(column);
            if (ground == null) continue;
            if (landing.isOpen(ground)) return ground;
            if (gap == null) gap = ground;
        }
        return gap != null ? gap : landing.layPlatform(target);
    }

    /** The surface, or under a roof the ground nearest to the height of {@code column}. */
    private BlockPos ground(BlockPos column) {
        if (!level.dimensionType().hasCeiling()) {
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            return surface.getY() >= bottom && surface.getY() <= top && isFree(surface) ? surface : null;
        }
        int height = Mth.clamp(column.getY(), bottom, top);
        for (int distance = 0; distance <= top - bottom; distance++) {
            BlockPos above = column.atY(height + distance);
            if (above.getY() <= top && isFree(above)) return above;
            BlockPos below = column.atY(height - distance);
            if (below.getY() >= bottom && isFree(below)) return below;
        }
        return null;
    }

    private boolean isOpen(BlockPos ground) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!isFree(ground.relative(side)) || !isFree(ground.relative(side).relative(side.getClockWise()))) return false;
        }
        return true;
    }

    private boolean isFree(BlockPos feet) {
        BlockPos floor = feet.below();
        BlockState ground = level.getBlockState(floor);
        if (!ground.isFaceSturdy(level, floor, Direction.UP) || ground.is(Blocks.MAGMA_BLOCK)) return false;
        for (int i = 0; i < HEADROOM; i++) {
            BlockPos pos = feet.above(i);
            BlockState state = level.getBlockState(pos);
            if (!state.getFluidState().isEmpty() || state.is(BlockTags.FIRE) || !state.getCollisionShape(level, pos).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private BlockPos layPlatform(BlockPos target) {
        BlockPos center = target.atY(platformHeight(target));
        BlockState stone = level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator
            ? generator.generatorSettings().value().defaultBlock() : Blocks.STONE.defaultBlockState();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-PLATFORM_RADIUS, -1, -PLATFORM_RADIUS),
                center.offset(PLATFORM_RADIUS, HEADROOM - 1, PLATFORM_RADIUS))) {
            level.setBlockAndUpdate(pos, pos.getY() < center.getY() ? stone : Blocks.AIR.defaultBlockState());
        }
        return center;
    }

    private int platformHeight(BlockPos target) {
        if (level.dimensionType().hasCeiling()) return Mth.clamp(target.getY(), bottom, top);
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING, target.getX(), target.getZ());
        return Mth.clamp(surface <= LevelCompat.bottom(level) ? VOID_HEIGHT : surface + 1, bottom, top);
    }
}
