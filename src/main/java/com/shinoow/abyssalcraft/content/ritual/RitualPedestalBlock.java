package com.shinoow.abyssalcraft.content.ritual;

import com.shinoow.abyssalcraft.core.block.DisplayedItem;
import com.shinoow.abyssalcraft.platform.block.InteractiveBlockCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Holds one offering for a ritual altar. */
public class RitualPedestalBlock extends InteractiveBlockCompat implements EntityBlock {

    public RitualPedestalBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AltarStone.PROPERTY, AltarStone.COBBLESTONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AltarStone.PROPERTY);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RitualPedestalBlockEntity pedestal) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), pedestal.removeOffering());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RitualPedestalBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return level.getBlockEntity(pos) instanceof RitualPedestalBlockEntity pedestal
            ? DisplayedItem.exchange(player, hand, pedestal.getOffering(), pedestal::setOffering) : InteractionResult.PASS;
    }
}
