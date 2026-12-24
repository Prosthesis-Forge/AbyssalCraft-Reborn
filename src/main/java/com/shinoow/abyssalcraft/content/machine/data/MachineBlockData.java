package com.shinoow.abyssalcraft.content.machine.data;

import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStands;
import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformers;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The tags of the machines. */
public final class MachineBlockData {

    private MachineBlockData() {}

    public static void tags(Tags tags) {
        EngraverRecipes.tags(tags);
        tags.pickaxe(0, BrewingStands.BLOCKS.names());
        tags.pickaxe(0, Machines.BLOCKS.names());
        tags.pickaxe(0, RendingPedestals.BLOCKS.names());
        tags.pickaxe(0, StateTransformers.BLOCKS.names());
        tags.pickaxe(8, "materializer");
        tags.block("minecraft:mineable/axe", "research_table");
    }
}
