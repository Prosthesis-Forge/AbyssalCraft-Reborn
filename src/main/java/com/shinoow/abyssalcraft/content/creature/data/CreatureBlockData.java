package com.shinoow.abyssalcraft.content.creature.data;

import com.shinoow.abyssalcraft.content.creature.block.TombstoneBlocks;
import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The kinds of creatures, and the tags and drops of heads, tombstones and what shoggoths leave behind. */
public final class CreatureBlockData {

    private CreatureBlockData() {}

    public static void tags(Tags tags) {
        tags.pickaxe(0, TombstoneBlocks.BLOCKS.names());
        tags.block("minecraft:mineable/shovel", "shoggoth_ooze", "shoggoth_biomass");
        tags.entity("shadow_creatures", "shadowcreature", "shadowmonster", "shadowbeast", "shadow_ghoul", "shadowboss");
        tags.entity("omothol_dwellers", "lesser_shoggoth", "shoggoth", "greater_shoggoth", "omothol_ghoul", "remnant",
            "jzaharminion", "jzahar");
        tags.entity("coralium_plague_carriers", "abyssalzombie", "coraliumsquid", "depths_ghoul", "dragonminion");
        tags.entity("dread_plague_carriers", "dreadling", "dreadspawn", "greaterdreadspawn", "lesserdreadbeast",
            "dreaded_ghoul", "dreadguard", "chagaroth", "chagarothfist", "chagarothspawn",
            "demon_chicken", "demon_cow", "demon_pig", "demon_sheep", "dreaded_abyssalnite_golem");
    }

    public static void loot(BlockLoot loot) {
        loot.nothing("shoggoth_ooze");
        loot.nothing("shoggoth_biomass");
    }
}
