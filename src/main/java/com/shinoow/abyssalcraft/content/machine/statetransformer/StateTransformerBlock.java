package com.shinoow.abyssalcraft.content.machine.statetransformer;

import com.shinoow.abyssalcraft.core.block.FacingBlock;
import com.shinoow.abyssalcraft.core.machine.TickingBlock;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class StateTransformerBlock extends FacingBlock implements TickingBlock {

    public static final BooleanProperty TABLET = BooleanProperty.create("tablet");
    private static final VoxelShape SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.0D, 14.4D);

    public StateTransformerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TABLET, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TABLET);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StateTransformerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return MenuCompat.openAt(level, pos, player);
    }

    @Override
    protected boolean feedsComparators() {
        return true;
    }

    /** Silent while the block works. */
    @Override
    protected int comparatorSignal(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StateTransformerBlockEntity transformer && transformer.processingTime() == 0
            ? super.comparatorSignal(level, pos) : 0;
    }
}
