package com.shinoow.abyssalcraft.content.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.core.world.ACDimensions;

/**
 * Liquid coralium turns the liquids and stones beside it at once, and what stone is left slowly becomes coralium stone.
 */
public final class LiquidCoraliumBlock extends LiquidBlock {

    /** The chance of each stone to become coralium stone in a random tick. */
    private static final float CORALIZING_CHANCE = 0.3F;

    public LiquidCoraliumBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!level.isClientSide() && level.getBiome(pos).is(BiomeTags.IS_OCEAN)
            && !ACConfig.destroyOcean.get()) {
            level.setBlockAndUpdate(pos, Blocks.COBBLESTONE.defaultBlockState());
            return;
        }
        if (!level.isClientSide()) transmuteNeighbors(level, pos);
        super.onPlace(state, level, pos, oldState, moved);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (!spreads(level) || level.getBiome(pos).is(ACBiomes.CORALIUM_LAKE)) return;
        for (Direction side : Direction.values()) {
            if (random.nextFloat() >= CORALIZING_CHANCE) continue;
            BlockPos beside = pos.relative(side);
            BlockState stone = level.getBlockState(beside);
            if (stone.is(BlockTags.BASE_STONE_OVERWORLD) || stone.is(BaseBlocks.ABYSSAL_STONE.get())) {
                level.setBlockAndUpdate(beside, BaseBlocks.CORALIUM_STONE.get().defaultBlockState());
            }
        }
    }

    private static boolean spreads(Level level) {
        return ACConfig.shouldSpread.get() || level.dimension() == ACDimensions.ABYSSAL_WASTELAND;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (level instanceof Level actualLevel && !actualLevel.isClientSide()
            && (direction != Direction.UP || ACConfig.breakLogic.get())) {
            transmute(actualLevel, neighborPos);
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    private static void transmuteNeighbors(Level level, BlockPos pos) {
        if (!spreads(level)) return;
        for (Direction direction : Direction.Plane.HORIZONTAL) transmute(level, pos.relative(direction));
        transmute(level, pos.below());
        if (ACConfig.breakLogic.get()) transmute(level, pos.above());
    }

    private static void transmute(Level level, BlockPos pos) {
        if (!spreads(level)) return;
        BlockState state = level.getBlockState(pos);
        if (level.getBiome(pos).is(BiomeTags.IS_OCEAN) && !ACConfig.destroyOcean.get()) {
            return;
        }
        if (!state.getFluidState().isEmpty()
            && !ModFluids.ANTIMATTER.is(state.getFluidState().getType())) {
            level.setBlockAndUpdate(pos, ModFluids.CORALIUM.block()
                .defaultBlockState());
        } else if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER)
            || state.is(Blocks.END_STONE)) {
            level.setBlockAndUpdate(pos, BaseBlocks.ABYSSAL_STONE.get().defaultBlockState());
        } else if (state.is(BlockTags.STONE_BRICKS)) {
            level.setBlockAndUpdate(pos, BaseBlocks.ABYSSAL_STONE_BRICK.get().defaultBlockState());
        } else if (state.is(BlockTags.STONE_ORE_REPLACEABLES)) {
            level.setBlockAndUpdate(pos, BaseBlocks.ABYSSAL_COBBLESTONE.get().defaultBlockState());
        }
    }
}
