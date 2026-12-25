package com.shinoow.abyssalcraft.content.building;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/** Grass that spreads over its soil and dies where it is covered and dark. */
public final class SpreadingGrassBlock extends SnowyDirtBlock {

    private static final int LIGHT_TO_LIVE = 4;
    private static final int THICKEST_COVER = 2;
    private static final int ATTEMPTS = 4;

    private final Supplier<Block> soil;
    private final int lightToSpread;
    private final boolean glitters;

    private SpreadingGrassBlock(Properties properties, Supplier<Block> soil, int lightToSpread, boolean glitters) {
        super(properties.randomTicks());
        this.soil = soil;
        this.lightToSpread = lightToSpread;
        this.glitters = glitters;
    }

    /** Grass that spreads in the dark. */
    static SpreadingGrassBlock dreadlands(Properties properties, Supplier<Block> soil) {
        return new SpreadingGrassBlock(properties, soil, 0, false);
    }

    /** Grass that spreads in the light, with the specks of a portal above it. */
    static SpreadingGrassBlock darklands(Properties properties, Supplier<Block> soil) {
        return new SpreadingGrassBlock(properties, soil, 9, true);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 3)) return;
        int light = level.getMaxLocalRawBrightness(pos.above());
        if (light < LIGHT_TO_LIVE && isCovered(level, pos)) {
            level.setBlockAndUpdate(pos, soil.get().defaultBlockState());
            return;
        }
        if (light < lightToSpread) return;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
            if (level.getBlockState(target).is(soil.get()) && !isCovered(level, target)
                && (lightToSpread == 0 || level.getMaxLocalRawBrightness(target.above()) >= LIGHT_TO_LIVE)) {
                level.setBlockAndUpdate(target, Block.updateFromNeighbourShapes(defaultBlockState(), level, target));
            }
        }
    }

    private static boolean isCovered(ServerLevel level, BlockPos pos) {
        return LevelCompat.lightLost(level, pos.above()) > THICKEST_COVER;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (glitters && random.nextInt(10) == 0 && ACConfig.particleBlock.get()) {
            level.addParticle(ParticleTypes.PORTAL, pos.getX() + random.nextFloat(), pos.getY() + 1.1D,
                pos.getZ() + random.nextFloat(), 0.0D, 0.0D, 0.0D);
        }
    }
}
