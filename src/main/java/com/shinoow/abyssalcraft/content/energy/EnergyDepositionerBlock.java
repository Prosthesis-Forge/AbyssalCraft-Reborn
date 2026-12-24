package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.block.BlockParticles;
import com.shinoow.abyssalcraft.core.machine.EnergyDropBlock;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** PE manipulator that distributes stored energy to nearby collectors. */
public class EnergyDepositionerBlock extends EnergyDropBlock implements EntityBlock {

    public EnergyDepositionerBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return MenuCompat.openAt(level, pos, player);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyDepositionerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide() || type != EnergyBlocks.ENERGY_DEPOSITIONER_BE.get()
            ? null
            : TickingBlockEntity.serverTicker();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof EnergyDepositionerBlockEntity depositioner && depositioner.isWorking()) {
            BlockParticles.show(level, pos, 0.9D, ParticleTypes.PORTAL);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.getBlock() != newState.getBlock()
            && level.getBlockEntity(pos) instanceof EnergyDepositionerBlockEntity depositioner) {
            Containers.dropContents(level, pos, depositioner);
            Block.popResource(level, pos, depositioner.removeProcessingStack());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
