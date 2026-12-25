package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.block.DisplayedItem;
import com.shinoow.abyssalcraft.core.energy.EnergyTier;
import com.shinoow.abyssalcraft.core.machine.TickingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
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

/** Single-slot collector that feeds PE into the displayed energy item. */
public class EnergyPedestalBlock extends TieredEnergyBlock implements TickingBlock {

    public static final BooleanProperty TILTED = BooleanProperty.create("tilted");
    private static final VoxelShape SHAPE = box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);

    public EnergyPedestalBlock(BlockBehaviour.Properties properties, EnergyTier tier) {
        super(properties, tier);
        registerDefaultState(stateDefinition.any().setValue(TILTED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TILTED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int rotation = Mth.floor(context.getRotation() * 16.0F / 360.0F + 0.5D) & 15;
        return defaultBlockState().setValue(TILTED, rotation % 4 != 0);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyPedestalBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return level.getBlockEntity(pos) instanceof EnergyPedestalBlockEntity pedestal
            ? DisplayedItem.exchange(player, hand, pedestal.getStoredItem(), pedestal::setStoredItem) : InteractionResult.PASS;
    }
}
