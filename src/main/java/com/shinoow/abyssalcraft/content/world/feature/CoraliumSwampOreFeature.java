package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

/** Config-driven Coralium ore passes for Overworld swamps and oceans. */
public final class CoraliumSwampOreFeature {

    /** What one kind of ore does differently from the options for coralium ore. */
    public record Settings(int attemptDivisor, int yOffset, boolean replaceExistingOres) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("attempt_divisor", 1).forGetter(Settings::attemptDivisor),
            Codec.INT.optionalFieldOf("y_offset", 0).forGetter(Settings::yOffset),
            Codec.BOOL.optionalFieldOf("replace_existing_ores", false).forGetter(Settings::replaceExistingOres)
        ).apply(instance, Settings::new));
    }

    private CoraliumSwampOreFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings kind) {
        int[] settings = ComplexConfig.coraliumOre();
        int attempts = settings[0] / kind.attemptDivisor();
        int changed = kind.replaceExistingOres()
            ? replaceExposedOres(level, random, origin, attempts, settings[2]) : 0;
        changed += generateStoneVeins(level, random, origin, attempts, settings[1], settings[2], kind.yOffset());
        return changed > 0;
    }

    private static int replaceExposedOres(WorldGenLevel level, RandomSource random, BlockPos origin,
                                           int attempts, int maximumY) {
        int changed = 0;
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockPos pos = new BlockPos(origin.getX() + random.nextInt(16), random.nextInt(Math.max(1, maximumY + 1)),
                origin.getZ() + random.nextInt(16));
            if (level.getBlockState(pos).is(Blocks.IRON_ORE) || level.getBlockState(pos).is(Blocks.COAL_ORE)) {
                level.setBlock(pos, OreBlocks.CORALIUM_ORE.get().defaultBlockState(), 2);
                changed++;
            }
        }
        return changed;
    }

    private static int generateStoneVeins(WorldGenLevel level, RandomSource random, BlockPos origin,
                                           int attempts, int veinSize, int maximumY, int yOffset) {
        int changed = 0;
        Direction[] directions = Direction.values();
        for (int vein = 0; vein < attempts; vein++) {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(
                origin.getX() + random.nextInt(16), random.nextInt(Math.max(1, maximumY)) + yOffset,
                origin.getZ() + random.nextInt(16));
            for (int block = 0; block < veinSize; block++) {
                if (level.getBlockState(cursor).is(BlockTags.STONE_ORE_REPLACEABLES)) {
                    level.setBlock(cursor, OreBlocks.CORALIUM_ORE.get().defaultBlockState(), 2);
                    changed++;
                }
                cursor.move(directions[random.nextInt(directions.length)]);
            }
        }
        return changed;
    }
}
