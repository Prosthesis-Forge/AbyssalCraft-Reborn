package com.shinoow.abyssalcraft.core.machine;

/** The block entity of a {@link TickingBlock}. */
public interface TickingBlockEntity {

    /** Runs every tick on the server while the chunk is loaded. */
    void serverTick();
}
