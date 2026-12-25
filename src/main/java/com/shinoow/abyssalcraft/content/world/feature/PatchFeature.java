package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** A group of plants, close together in the middle and sparse at its edge. */
public final class PatchFeature {

    /** @param spread half of the plants are about this far from the middle */
    public record Settings(List<BlockState> plants, int tries, int spread) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.listOf().fieldOf("plants").forGetter(Settings::plants),
            Codec.intRange(1, 128).fieldOf("tries").forGetter(Settings::tries),
            Codec.intRange(1, 6).fieldOf("spread").forGetter(Settings::spread)
        ).apply(instance, Settings::new));
    }

    /** How far from the height of the middle a plant may be. */
    private static final int STEP = 4;

    private PatchFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        boolean placed = false;
        for (int index = 0; index < settings.tries(); index++) {
            BlockPos pos = Ground.settle(level, origin.offset(aside(random, settings), 0, aside(random, settings)), Direction.DOWN, STEP);
            BlockState plant = settings.plants().get(random.nextInt(settings.plants().size()));
            if (pos == null || !level.isEmptyBlock(pos) || !plant.canSurvive(level, pos)) continue;
            Ground.set(level, pos, plant);
            placed = true;
        }
        return placed;
    }

    private static int aside(RandomSource random, Settings settings) {
        return (int) Math.round(Math.max(-2.0D, Math.min(2.0D, random.nextGaussian())) * settings.spread());
    }
}
