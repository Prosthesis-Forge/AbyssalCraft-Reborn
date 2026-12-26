package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;

/** A hollow in the ground with something soft at its bottom. */
public final class PitFeature {

    /**
     * @param bottom covers the deep part
     * @param slope  covers the way down
     */
    public record Settings(BlockState bottom, BlockState slope) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("bottom").forGetter(Settings::bottom),
            BlockState.CODEC.fieldOf("slope").forGetter(Settings::slope)
        ).apply(instance, Settings::new));
    }

    private static final int REACH = 9;
    /** How much the ground may rise or fall around a pit. */
    private static final int TOLERANCE = 4;
    private static final int DEEPEST = 3;
    /** The bottom is this thick. */
    private static final int LAYERS = 2;

    private PitFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        Grain grain = new Grain(random);
        double size = 3.5D + random.nextDouble() * 4.0D;
        double stretch = 0.7D + random.nextDouble() * 0.7D;
        Map<BlockPos, Integer> depths = new HashMap<>();
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                double inside = size - Math.sqrt(x * x * stretch + z * z / stretch) + grain.at(x * 0.35D, z * 0.35D) * 1.8D;
                if (inside <= 0.0D) continue;
                BlockPos ground = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, origin.offset(x, 0, z)).below();
                if (!Ground.carries(level, ground) || !Ground.isOpen(level, ground.above())) return false;
                lowest = Math.min(lowest, ground.getY());
                highest = Math.max(highest, ground.getY());
                depths.put(ground, Math.min(DEEPEST, (int) (inside * 0.8D)));
            }
        }
        if (depths.isEmpty() || highest - lowest > TOLERANCE) return false;

        depths.forEach((ground, depth) -> {
            for (int below = 0; below < depth; below++) Ground.set(level, ground.below(below), Blocks.AIR.defaultBlockState());
            for (int layer = 0; layer < LAYERS; layer++) {
                Ground.set(level, ground.below(depth + layer), depth >= DEEPEST - 1 ? settings.bottom() : settings.slope());
            }
        });
        return true;
    }
}
