package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Coralium ore below swamps and oceans. It lies under the bed of the water, less of it the deeper one digs. */
public final class CoraliumOreFeature {

    /**
     * What one place does differently from the options for coralium ore.
     *
     * @param depth how far below the bed the ore reaches
     */
    public record Settings(int attemptDivisor, int depth, boolean replaceExistingOres) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("attempt_divisor", 1).forGetter(Settings::attemptDivisor),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("depth").forGetter(Settings::depth),
            Codec.BOOL.optionalFieldOf("replace_existing_ores", false).forGetter(Settings::replaceExistingOres)
        ).apply(instance, Settings::new));
    }

    private static final Direction[] DIRECTIONS = Direction.values();

    private CoraliumOreFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings kind) {
        int[] options = ComplexConfig.coraliumOre();
        int attempts = options[0] / kind.attemptDivisor();
        int highest = options[2];
        int changed = 0;
        if (kind.replaceExistingOres()) {
            for (int attempt = 0; attempt < attempts; attempt++) {
                BlockPos pos = column(random, origin).atY(random.nextInt(Math.max(1, highest + 1)));
                BlockState ore = level.getBlockState(pos);
                if (ore.is(Blocks.IRON_ORE) || ore.is(Blocks.COAL_ORE)) changed += place(level, pos);
            }
        }
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockPos column = column(random, origin);
            int bed = Math.min(highest, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, column.getX(), column.getZ()));
            int y = bed - Math.abs(random.nextInt(kind.depth()) - random.nextInt(kind.depth()));
            changed += placeVein(level, random, column.atY(Math.max(y, LevelCompat.bottom(level))), options[1]);
        }
        return changed > 0;
    }

    private static BlockPos column(RandomSource random, BlockPos origin) {
        return origin.offset(random.nextInt(16), 0, random.nextInt(16));
    }

    /** A vein that wanders through the stone. */
    private static int placeVein(WorldGenLevel level, RandomSource random, BlockPos start, int size) {
        int changed = 0;
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int block = 0; block < size; block++) {
            BlockState stone = level.getBlockState(pos);
            if (stone.is(BlockTags.STONE_ORE_REPLACEABLES) || stone.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) changed += place(level, pos);
            pos.move(DIRECTIONS[random.nextInt(DIRECTIONS.length)]);
        }
        return changed;
    }

    private static int place(WorldGenLevel level, BlockPos pos) {
        level.setBlock(pos, OreBlocks.CORALIUM_ORE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        return 1;
    }
}
