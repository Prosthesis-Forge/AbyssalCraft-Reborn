package com.shinoow.abyssalcraft.content.building.data;

import com.shinoow.abyssalcraft.content.building.Stone;
import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The tags and the drops of the building blocks. */
public final class BuildingBlockData {

    private static final String[] WOODS = {"darklands_oak", "dreadwood"};
    private static final String[] LOGS = {"darklands_oak_log", "dreadwood_log", "dead_tree_log"};
    private static final String[] DEITIES = {"cthulhu", "hastur", "jzahar", "azathoth", "nyarlathotep", "yog_sothoth",
        "shub_niggurath"};

    private BuildingBlockData() {}

    public static void tags(Tags tags) {
        for (Stone stone : Stone.values()) {
            tags.pickaxe(stone.toolLevel(), stone.blocks());
            for (String block : stone.blocks()) shape(tags, block);
        }
        for (String stone : new String[] {"darkstone", "abyssal_stone", "coralium_stone"}) {
            int level = stone.equals("abyssal_stone") ? Stone.ABYSSAL.toolLevel() : 0;
            tags.pickaxe(level, stone + "_button", stone + "_pressure_plate");
            tags.both("minecraft:stone_buttons", stone + "_button");
            tags.both("minecraft:buttons", stone + "_button");
            tags.block("minecraft:stone_pressure_plates", stone + "_pressure_plate");
            tags.block("minecraft:pressure_plates", stone + "_pressure_plate");
        }
        tags.pickaxe(3, "glowing_darkstone_bricks");
        tags.block("minecraft:dragon_immune", "omothol_stone");
        for (Stone stone : new Stone[] {Stone.ETHAXIUM, Stone.DARK_ETHAXIUM}) {
            tags.block("minecraft:dragon_immune", stone.blocks().toArray(String[]::new));
            tags.block("minecraft:wither_immune", stone.blocks().toArray(String[]::new));
        }
        woods(tags);
        decoration(tags);
    }

    private static void shape(Tags tags, String block) {
        if (block.endsWith("_slab")) tags.both("minecraft:slabs", block);
        else if (block.endsWith("_stairs")) tags.both("minecraft:stairs", block);
        else if (block.endsWith("_wall")) tags.both("minecraft:walls", block);
        else if (block.endsWith("_fence")) tags.both("minecraft:fences", block);
    }

    private static void woods(Tags tags) {
        tags.both("minecraft:logs_that_burn", LOGS);
        for (String wood : WOODS) {
            tags.both("minecraft:planks", wood + "_planks");
            tags.both("minecraft:wooden_slabs", wood + "_slab");
            tags.both("minecraft:wooden_stairs", wood + "_stairs");
            tags.both("minecraft:wooden_fences", wood + "_fence");
            tags.both("minecraft:fence_gates", wood + "_fence_gate");
            tags.both("minecraft:wooden_doors", wood + "_door");
            tags.both("minecraft:wooden_buttons", wood + "_button");
            tags.both("minecraft:wooden_pressure_plates", wood + "_pressure_plate");
            tags.both("minecraft:saplings", wood + "_sapling");
            tags.both("minecraft:leaves", wood + "_leaves");
            tags.block("minecraft:mineable/hoe", wood + "_leaves");
        }
    }

    private static void decoration(Tags tags) {
        for (String deity : DEITIES) {
            tags.pickaxe(0, "decorative_" + deity + "_statue");
            tags.block("shoggoth_worship_targets", "decorative_" + deity + "_statue");
        }
        tags.pickaxe(0, "mural", "summoning_statue");
        tags.pickaxe(3, "altar");
        storage(tags, "abyssalnite", 2);
        storage(tags, "refined_coralium", 5);
        storage(tags, "dreadium", 6);
        storage(tags, "ethaxium", 8);
        tags.block("minecraft:mineable/shovel", "darklands_grass", "dreadlands_dirt",
            "dreadlands_grass", "dreadlands_muck", "abyssal_sand", "fused_abyssal_sand");
        tags.block("minecraft:dirt", "darklands_grass", "dreadlands_dirt", "dreadlands_grass");
        tags.block("minecraft:animals_spawnable_on", "darklands_grass");
        tags.pickaxe(3, "calcified_stone");
        tags.both("minecraft:sand", "abyssal_sand");
        tags.both("c:glass_blocks/colorless", "abyssal_sand_glass");
    }

    private static void storage(Tags tags, String metal, int level) {
        String block = "block_of_" + metal;
        tags.pickaxe(level, block);
        tags.block("minecraft:beacon_base_blocks", block);
        tags.both("c:storage_blocks/" + metal, block);
        tags.both("c:storage_blocks", "#c:storage_blocks/" + metal);
    }

    public static void loot(BlockLoot loot) {
        for (Stone stone : Stone.values()) {
            for (String block : stone.blocks()) if (block.endsWith("_slab")) loot.slab(block);
        }
        loot.silkTouch("darkstone", "darkstone_cobblestone");
        loot.silkTouch("abyssal_stone", "abyssal_cobblestone");
        loot.silkTouch("dreadstone", "dreadstone_cobblestone");
        loot.silkTouch("elysian_stone", "elysian_cobblestone");
        loot.silkTouch("coralium_stone", "coralium_cobblestone");
        for (String wood : WOODS) {
            loot.slab(wood + "_slab");
            loot.door(wood + "_door");
            loot.leaves(wood + "_leaves", wood + "_sapling");
        }
        loot.onlyIn("summoning_statue", "part", "lower");
        loot.silkTouch("darklands_grass", "minecraft:dirt");
        loot.silkTouch("dreadlands_grass", "dreadlands_dirt");
        loot.oneOf("calcified_stone", 3, "crystal_calcium", "crystal_shard_calcium");
        loot.other("fused_abyssal_sand", "abyssal_sand");
    }
}
