package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;

/** A shallow pool with a rim of rock. It lies as low as the ground around it, so that it never runs out. */
public final class PoolFeature {

    /** @param crust some blocks of the rim are this one */
    public record Settings(BlockState liquid, BlockState rim, BlockState crust) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("liquid").forGetter(Settings::liquid),
            BlockState.CODEC.fieldOf("rim").forGetter(Settings::rim),
            BlockState.CODEC.fieldOf("crust").forGetter(Settings::crust)
        ).apply(instance, Settings::new));
    }

    private static final int REACH = 9;
    /** How much the ground may rise or fall around a pool. */
    private static final int TOLERANCE = 3;

    private PoolFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        Grain grain = new Grain(random);
        double size = 3.0D + random.nextDouble() * 3.5D;
        double stretch = 0.7D + random.nextDouble() * 0.7D;
        Map<BlockPos, Integer> depths = new HashMap<>();
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                double inside = size - Math.sqrt(x * x * stretch + z * z / stretch) + grain.at(x * 0.35D, z * 0.35D) * 1.8D;
                if (inside <= -1.5D) continue;
                BlockPos column = new BlockPos(origin.getX() + x, 0, origin.getZ() + z);
                BlockPos ground = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, column).below();
                if (!Ground.carries(level, ground)) return false;
                lowest = Math.min(lowest, ground.getY());
                highest = Math.max(highest, ground.getY());
                // Zero is the rim.
                depths.put(column, inside <= 0.0D ? 0 : 1 + (int) Math.min(2.0D, inside * 0.6D));
            }
        }
        if (depths.isEmpty() || highest - lowest > TOLERANCE) return false;

        int surface = lowest;
        depths.forEach((column, depth) -> {
            BlockPos top = column.atY(surface);
            if (depth == 0) {
                if (touchesLiquid(depths, column)) Ground.set(level, top, rim(random, settings));
                return;
            }
            for (int y = surface + 1; y <= surface + TOLERANCE + 1; y++) Ground.set(level, column.atY(y), Blocks.AIR.defaultBlockState());
            for (int below = 0; below < depth; below++) Ground.set(level, top.below(below), settings.liquid());
            for (int below = depth; below < depth + 2; below++) Ground.set(level, top.below(below), rim(random, settings));
            // A deep place next to a shallow one or the rim has a wall.
            for (Direction side : Direction.Plane.HORIZONTAL) {
                int beside = depths.getOrDefault(column.relative(side), 0);
                for (int below = Math.max(1, beside); below < depth; below++) {
                    Ground.set(level, top.relative(side).below(below), rim(random, settings));
                }
            }
        });
        return true;
    }

    private static boolean touchesLiquid(Map<BlockPos, Integer> depths, BlockPos column) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (depths.getOrDefault(column.offset(x, 0, z), 0) > 0) return true;
            }
        }
        return false;
    }

    private static BlockState rim(RandomSource random, Settings settings) {
        return random.nextInt(4) == 0 ? settings.crust() : settings.rim();
    }
}
