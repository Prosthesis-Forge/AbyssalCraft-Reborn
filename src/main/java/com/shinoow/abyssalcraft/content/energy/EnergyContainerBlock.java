package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.energy.EnergyTier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Two-slot PE buffer: input items charge the block and output items are charged by it. */
public class EnergyContainerBlock extends TieredEnergyBlock {

    public EnergyContainerBlock(BlockBehaviour.Properties properties, EnergyTier tier) {
        super(properties, tier);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyContainerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide() || type != EnergyBlocks.ENERGY_CONTAINER_BE.get()
            ? null
            : TickingBlockEntity.serverTicker();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.getBlock() != newState.getBlock()
            && level.getBlockEntity(pos) instanceof EnergyContainerBlockEntity container) {
            Containers.dropContents(level, pos, container);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return MenuCompat.openAt(level, pos, player);
    }
}
