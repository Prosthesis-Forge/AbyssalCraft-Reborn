package com.shinoow.abyssalcraft.core.machine;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;

/** A block entity that works every tick on the server. */
public interface TickingBlockEntity {

    /** Called once per server tick while the chunk is loaded. */
    void serverTick();

    /**
     * A {@link BlockEntityTicker} that forwards to {@link #serverTick()} for any block entity
     * implementing this interface. Blocks should only return it on the logical server
     * ({@code level.isClientSide() == false}).
     */
    static <T extends BlockEntity> BlockEntityTicker<T> serverTicker() {
        return (level, pos, state, be) -> {
            if (be instanceof TickingBlockEntity ticking) {
                ticking.serverTick();
            }
        };
    }
}
