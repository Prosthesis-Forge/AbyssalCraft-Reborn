package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/** A spire of rock that leans, with smaller ones that lean away from its foot. In caves they also hang from above. */
public final class SpireFeature {

    /**
     * @param vein    runs through the rock in bands
     * @param tallest the height of the tallest spire; most are smaller
     */
    public record Settings(BlockState rock, BlockState vein, int tallest, boolean hanging) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("rock").forGetter(Settings::rock),
            BlockState.CODEC.fieldOf("vein").forGetter(Settings::vein),
            Codec.intRange(2, 24).fieldOf("tallest").forGetter(Settings::tallest),
            Codec.BOOL.optionalFieldOf("hanging", false).forGetter(Settings::hanging)
        ).apply(instance, Settings::new));
    }

    private static final double FULL_TURN = 2.0D * Math.PI;
    /** How deep the foot goes, so that it does not end in the air on a slope. */
    private static final int DEPTH = 4;

    private final WorldGenLevel level;
    private final RandomSource random;
    private final Settings settings;
    private final Grain grain;
    private final Direction down;

    private SpireFeature(WorldGenLevel level, RandomSource random, Settings settings) {
        this.level = level;
        this.random = random;
        this.settings = settings;
        this.grain = new Grain(random);
        this.down = settings.hanging() ? Direction.UP : Direction.DOWN;
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        return new SpireFeature(level, random, settings).group(origin);
    }

    private boolean group(BlockPos origin) {
        BlockPos foot = Ground.settle(level, origin, down, 1);
        if (foot == null) return false;
        double height = settings.tallest() * (0.5D + 0.5D * random.nextDouble());
        double angle = random.nextDouble() * FULL_TURN;
        spire(foot, height, angle);
        int others = 1 + random.nextInt(4);
        for (int other = 0; other < others; other++) {
            angle += FULL_TURN / others + random.nextDouble() - 0.5D;
            double distance = 2.0D + height * 0.12D + random.nextDouble() * 3.0D;
            BlockPos beside = Ground.settle(level, foot.offset((int) Math.round(Math.cos(angle) * distance), 0,
                (int) Math.round(Math.sin(angle) * distance)), down, DEPTH);
            if (beside != null) spire(beside, height * (0.2D + 0.4D * random.nextDouble()), angle);
        }
        return true;
    }

    private void spire(BlockPos foot, double height, double angle) {
        double radius = 0.7D + height * 0.12D;
        double lean = height * (0.1D + 0.25D * random.nextDouble());
        for (int step = -DEPTH; step < height; step++) {
            double along = Math.max(0, step) / height;
            double x = Math.cos(angle) * lean * along * along;
            double z = Math.sin(angle) * lean * along * along;
            double size = radius * Math.pow(1.0D - along, 0.8D);
            int reach = (int) Math.ceil(size) + 1;
            BlockPos middle = foot.offset((int) Math.round(x), 0, (int) Math.round(z)).relative(down, -step);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    BlockPos pos = middle.offset(dx, 0, dz);
                    double distance = Math.hypot(pos.getX() - foot.getX() - x, pos.getZ() - foot.getZ() - z);
                    // Edges run up the rock, so the grain changes slowly with the height.
                    double edge = grain.at(pos.getX() * 0.9D + step * 0.12D, pos.getZ() * 0.9D) * 0.5D;
                    if (dx == 0 && dz == 0 || distance + edge < size) Ground.fill(level, pos, rock(pos));
                }
            }
        }
    }

    private BlockState rock(BlockPos pos) {
        double band = grain.at(pos.getY() * 0.45D, (pos.getX() + pos.getZ()) * 0.06D + 50.0D);
        return band > 0.45D ? settings.vein() : settings.rock();
    }
}
