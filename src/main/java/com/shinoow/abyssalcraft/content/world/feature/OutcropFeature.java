package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Rock that looks out of the ground, with broken pieces around it. */
public final class OutcropFeature {

    /** @param rubble some blocks of the rock are broken; {@code pieces} lie around it */
    public record Settings(BlockState rock, BlockState rubble, BlockState pieces) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("rock").forGetter(Settings::rock),
            BlockState.CODEC.fieldOf("rubble").forGetter(Settings::rubble),
            BlockState.CODEC.fieldOf("pieces").forGetter(Settings::pieces)
        ).apply(instance, Settings::new));
    }

    private static final int REACH = 5;
    /** How deep the rock goes, so that it does not end in the air on a slope. */
    private static final int DEPTH = 3;

    private OutcropFeature() {}

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        if (!isRockOrSoil(level, origin.below())) return false;
        Grain grain = new Grain(random);
        double size = 1.6D + random.nextDouble() * 1.6D;
        double stretch = 0.75D + random.nextDouble() * 0.55D;
        double height = 0.7D + random.nextDouble() * 0.5D;
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                double flat = x * x * stretch + z * z / stretch;
                boolean rock = false;
                for (int y = REACH; y >= -DEPTH; y--) {
                    double distance = Math.sqrt(flat + Math.max(0, y * y) / height) + grain.at(x * 0.9D + y * 5, z * 0.9D) * 0.9D;
                    // Below the ground the rock is as wide as at its foot.
                    if (y < 0 ? !rock : distance >= size) continue;
                    rock = true;
                    BlockPos pos = origin.offset(x, y, z);
                    if (y < 0 && !level.isEmptyBlock(pos)) break;
                    level.setBlock(pos, random.nextInt(5) == 0 ? settings.rubble() : settings.rock(), Block.UPDATE_CLIENTS);
                }
                if (!rock && flat < REACH * REACH && random.nextInt(7) == 0) piece(level, origin.offset(x, 0, z), settings.pieces());
            }
        }
        return true;
    }

    private static void piece(WorldGenLevel level, BlockPos column, BlockState piece) {
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, column);
        if (Math.abs(pos.getY() - column.getY()) <= DEPTH && level.isEmptyBlock(pos) && isRockOrSoil(level, pos.below())) {
            level.setBlock(pos, piece, Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isRockOrSoil(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isFaceSturdy(level, pos, Direction.UP) && state.getFluidState().isEmpty();
    }
}
