package com.shinoow.abyssalcraft.content.energy.data;

import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The tags of the blocks of Potential Energy. */
public final class EnergyBlockData {

    private EnergyBlockData() {}

    public static void tags(Tags tags) {
        tags.pickaxe(0, EnergyBlocks.BLOCKS.names());
        tags.block("shoggoth_worship_targets", EnergyBlocks.BLOCKS.names().stream()
            .filter(name -> name.endsWith("_statue")).toArray(String[]::new));
    }
}
