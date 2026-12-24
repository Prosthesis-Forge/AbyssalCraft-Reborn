package com.shinoow.abyssalcraft.content.creature.data;

import com.shinoow.abyssalcraft.content.creature.block.GhoulHeadBlocks;
import com.shinoow.abyssalcraft.content.creature.block.TombstoneBlocks;
import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The tags and the drops of the heads, the tombstones and what shoggoths leave behind. */
public final class CreatureBlockData {

    private CreatureBlockData() {}

    public static void tags(Tags tags) {
        tags.pickaxe(0, GhoulHeadBlocks.BLOCKS.names());
        tags.pickaxe(0, TombstoneBlocks.BLOCKS.names());
        tags.block("minecraft:mineable/shovel", "shoggoth_ooze", "shoggoth_biomass");
    }

    public static void loot(BlockLoot loot) {
        loot.nothing("shoggoth_ooze");
        loot.nothing("shoggoth_biomass");
    }
}
