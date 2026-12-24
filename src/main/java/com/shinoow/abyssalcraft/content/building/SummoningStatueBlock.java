package com.shinoow.abyssalcraft.content.building;

import java.util.Locale;

import com.shinoow.abyssalcraft.core.block.FacingShape;
import com.shinoow.abyssalcraft.platform.block.HorizontalBlockCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A statue of three blocks that stand and fall together. */
public final class SummoningStatueBlock extends HorizontalBlockCompat {

    /** The parts from the ground up. */
    public enum Part implements StringRepresentable {

        LOWER(new FacingShape(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D)),
        MIDDLE(new FacingShape(0.0D, 0.0D, 1.5D, 16.0D, 16.0D, 13.0D)),
        UPPER(new FacingShape(0.0D, 0.0D, 3.0D, 16.0D, 15.0D, 11.0D));

        private final FacingShape shape;

        Part(FacingShape shape) {
            this.shape = shape;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    private static final Part[] PARTS = Part.values();

    public SummoningStatueBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PART, Part.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        for (int height = 1; height < PARTS.length; height++) {
            BlockPos above = context.getClickedPos().above(height);
            if (!level.isInWorldBounds(above) || !level.getBlockState(above).canBeReplaced(context)) return null;
        }
        return super.getStateForPlacement(context);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        for (int height = 1; height < PARTS.length; height++) {
            level.setBlock(pos.above(height), state.setValue(PART, PARTS[height]), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        int next = state.getValue(PART).ordinal() + direction.getStepY();
        boolean belongs = direction.getAxis().isVertical() && next >= 0 && next < PARTS.length;
        return belongs && !isPart(neighbor, PARTS[next]) ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    /** Only the lowest part drops the statue, so it has to go first and with the tool of the player. */
    @Override
    protected void beforeBreaking(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos foot = pos.below(state.getValue(PART).ordinal());
        if (level.isClientSide() || foot.equals(pos) || !isPart(level.getBlockState(foot), Part.LOWER)) return;
        level.destroyBlock(foot, !player.isCreative() && player.hasCorrectToolForDrops(state), player);
    }

    private boolean isPart(BlockState state, Part part) {
        return state.is(this) && state.getValue(PART) == part;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PART).shape.facing(state.getValue(FACING));
    }
}
