package com.shinoow.abyssalcraft.core.energy;

import net.minecraft.world.Container;

/**
 * A block that an energy item can be placed in by hand: slot 0 drains the item into the block, slot 1 fills
 * it from the block.
 */
public interface EnergyItemHolder extends Container {}
