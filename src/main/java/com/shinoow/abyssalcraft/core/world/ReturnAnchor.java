package com.shinoow.abyssalcraft.core.world;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** A block entity that travellers from another dimension arrive at, as listed in {@link PortalAnchorIndex}. */
public interface ReturnAnchor {

    /** Whether this anchor is open and its portal leads back to {@code dimension}. */
    boolean returnsTo(ResourceKey<Level> dimension);
}
