package com.shinoow.abyssalcraft.core.machine;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A block whose block entity is a {@link TickingBlockEntity}. */
public interface TickingBlock extends EntityBlock {

    @Override
    default <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return (world, pos, current, blockEntity) -> {
            if (blockEntity instanceof TickingBlockEntity ticking) ticking.serverTick();
        };
    }
}
