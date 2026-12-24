package com.shinoow.abyssalcraft.content.transfer;

import com.shinoow.abyssalcraft.core.block.BlockParticles;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SpiritAltarBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = box(2.4, 0.0, 2.4, 13.6, 10.4, 13.6);

    public SpiritAltarBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpiritAltarBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof SpiritAltarBlockEntity altar && altar.isEnabled()) {
            BlockParticles.show(level, pos, 0.7D, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SMOKE);
        }
    }

    /** Shows the players around that the altar was switched on or off. */
    @Override
    public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int event, int data) {
        if (level.isClientSide() && level.getBlockEntity(pos) instanceof SpiritAltarBlockEntity altar) {
            BlockParticles.show(level, pos, 1.0D, altar.isEnabled() ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ANGRY_VILLAGER);
        }
        return true;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide() || type != TransferContent.SPIRIT_ALTAR_BE.get()) {
            return null;
        }
        return TickingBlockEntity.serverTicker();
    }
}
