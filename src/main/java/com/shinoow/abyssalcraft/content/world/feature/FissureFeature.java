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

/** A jagged crack in the ground with something glowing at its bottom. */
public final class FissureFeature {

    /**
     * @param ground the rock that breaks; what somebody built stays whole
     * @param rim    what the rock along the edges has turned into
     * @param glow   lies at the bottom
     */
    public record Settings(BlockState ground, BlockState rim, BlockState glow) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("ground").forGetter(Settings::ground),
            BlockState.CODEC.fieldOf("rim").forGetter(Settings::rim),
            BlockState.CODEC.fieldOf("glow").forGetter(Settings::glow)
        ).apply(instance, Settings::new));
    }

    private static final double HALF_TURN = Math.PI;
    /** With the rim, this stays within the neighbouring chunks. */
    private static final int REACH = 14;
    /** How much the ground may rise or fall along the crack. */
    private static final int TOLERANCE = 5;
    private static final double DEEPEST = 6.0D;
    private static final double WIDEST = 1.4D;
    private static final double STEP = 0.5D;

    private final WorldGenLevel level;
    private final RandomSource random;
    private final BlockPos origin;
    private final Settings settings;
    /** How deep the crack is in each column, by the column at the height of the origin. */
    private final Map<BlockPos, Integer> depths = new HashMap<>();

    private FissureFeature(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        this.level = level;
        this.random = random;
        this.origin = origin;
        this.settings = settings;
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        FissureFeature fissure = new FissureFeature(level, random, origin, settings);
        double heading = random.nextDouble() * 2.0D * HALF_TURN;
        fissure.tear(0.0D, 0.0D, heading, fissure.between(7.0D, 13.0D), 1.0D);
        fissure.tear(0.0D, 0.0D, heading + HALF_TURN, fissure.between(7.0D, 13.0D), 1.0D);
        return fissure.open();
    }

    /** One arm of the crack. It gets narrower and shallower, turns sharply now and then, and may split once. */
    private void tear(double x, double z, double heading, double length, double size) {
        double split = size == 1.0D && random.nextBoolean() ? between(0.2D, 0.6D) * length : length;
        for (double way = 0.0D; way < length; way += STEP) {
            double share = size * (1.0D - way / length);
            mark(x, z, 0.4D + (WIDEST - 0.4D) * share, 1.0D + (DEEPEST - 1.0D) * share);
            if (way < split && way + STEP >= split) {
                tear(x, z, heading + (random.nextBoolean() ? 1.0D : -1.0D), length * 0.5D, share);
            }
            if (random.nextInt(6) == 0) heading += between(-0.9D, 0.9D);
            x += Math.cos(heading) * STEP;
            z += Math.sin(heading) * STEP;
        }
    }

    private void mark(double x, double z, double half, double depth) {
        for (int column = (int) Math.ceil(x - half); column <= x + half; column++) {
            for (int row = (int) Math.ceil(z - half); row <= z + half; row++) {
                double inside = 1.0D - Math.hypot(column - x, row - z) / (half + 0.3D);
                if (inside <= 0.0D || Math.max(Math.abs(column), Math.abs(row)) > REACH) continue;
                depths.merge(origin.offset(column, 0, row), (int) Math.ceil(depth * Math.min(1.0D, inside * 2.0D)), Math::max);
            }
        }
    }

    private boolean open() {
        Map<BlockPos, Integer> grounds = new HashMap<>();
        for (Map.Entry<BlockPos, Integer> column : depths.entrySet()) {
            BlockPos ground = ground(column.getKey());
            if (ground != null) grounds.put(ground, column.getValue());
        }
        // Less than half of a crack is only a hole.
        if (grounds.size() * 2 < depths.size()) return false;
        grounds.forEach((ground, depth) -> {
            for (int below = 0; below < depth; below++) Ground.set(level, ground.below(below), Blocks.AIR.defaultBlockState());
            Ground.set(level, ground.below(depth), depth > 1 && random.nextInt(5) != 0 ? settings.glow() : settings.rim());
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos beside = ground(origin.offset(ground.getX() - origin.getX(), 0, ground.getZ() - origin.getZ()).relative(side));
                if (beside != null && !depths.containsKey(beside.atY(origin.getY())) && random.nextInt(3) != 0) {
                    Ground.set(level, beside, settings.rim());
                }
            }
        });
        return true;
    }

    /** The highest block of a column, or {@code null} if it is another rock or not about as high as the origin. */
    private BlockPos ground(BlockPos column) {
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, column).below();
        return Math.abs(ground.getY() + 1 - origin.getY()) <= TOLERANCE && level.getBlockState(ground).is(settings.ground().getBlock())
            ? ground : null;
    }

    private double between(double least, double most) {
        return least + random.nextDouble() * (most - least);
    }
}
