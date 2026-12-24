package com.shinoow.abyssalcraft.content.material.data;

import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import java.util.Collections;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

/** The recipes of the metals, gems, crystals and the other materials. */
public final class MaterialRecipes {

    private static final String[] METALS = {"abyssalnite", "refined_coralium", "dreadium", "ethaxium"};
    private static final int LARGEST_GEM_CLUSTER = 9;

    private MaterialRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        for (String metal : METALS) {
            packs(recipes, metal + "_nugget", metal + "_ingot", "block_of_" + metal);
        }
        for (Crystals.Element element : Crystals.ELEMENTS) {
            String name = element.name();
            packs(recipes, "crystal_fragment_" + name, "crystal_shard_" + name, "crystal_" + name, name + "_crystal_cluster");
        }
        for (String size : new String[] {"crystal_", "crystal_shard_", "crystal_fragment_"}) compounds(recipes, size);
        gemClusters(recipes);
        shadow(recipes);
        crafted(recipes);
        smelted(recipes);
    }

    /** Nine of one item for one of the next, and back. */
    private static void packs(Recipes recipes, String... sizes) {
        int largest = sizes.length - 1;
        for (int size = 0; size < largest; size++) {
            String small = sizes[size];
            String large = sizes[size + 1];
            if (size + 1 < largest) recipes.from(small);
            recipes.packed(large, small);
            if (size > 0) recipes.from(large);
            recipes.split(small, 9, large);
        }
    }

    /** The compounds, each from crystals of its elements of the same size. */
    private static void compounds(Recipes recipes, String size) {
        String oxygen = size + "oxygen";
        recipes.from("elements").cross(size + "methane", size + "hydrogen", size + "carbon");
        recipes.from("elements").shaped(size + "nitrate", keys('#', size + "nitrogen", '%', oxygen), " # ", "%%%");
        recipes.from("elements").shaped(size + "silica", keys('#', size + "silicon", '%', oxygen), "%#%");
        recipes.from("elements").shaped(size + "alumina", keys('#', size + "aluminium", '%', oxygen), " # ", "%%%", " # ");
        recipes.from("elements").shaped(size + "magnesia", keys('#', size + "magnesium", '%', oxygen), "#%");
    }

    /** Coralium gems pressed together: from loose gems, from smaller clusters, and back. */
    private static void gemClusters(Recipes recipes) {
        String gem = "coralium_gem";
        for (int size = 2; size <= LARGEST_GEM_CLUSTER; size++) {
            String cluster = gemCluster(size);
            recipes.shapeless(cluster, 1, Collections.nCopies(size, gem).toArray(String[]::new));
            recipes.from(cluster).split(gem, size, cluster);
        }
        recipes.from("a_cluster_and_a_gem").shapeless(gemCluster(3), 1, gemCluster(2), gem);
        recipes.from("two_clusters").shapeless(gemCluster(4), 1, gemCluster(2), gemCluster(2));
        recipes.from("two_clusters").shapeless(gemCluster(5), 1, gemCluster(2), gemCluster(3));
        recipes.from("two_clusters").shapeless(gemCluster(6), 1, gemCluster(3), gemCluster(3));
        recipes.from("three_clusters").shapeless(gemCluster(6), 1, gemCluster(2), gemCluster(2), gemCluster(2));
        recipes.from("two_clusters").shapeless(gemCluster(7), 1, gemCluster(4), gemCluster(3));
        recipes.from("two_clusters").shapeless(gemCluster(8), 1, gemCluster(4), gemCluster(4));
        recipes.from("four_clusters").shapeless(gemCluster(8), 1, gemCluster(2), gemCluster(2), gemCluster(2), gemCluster(2));
        recipes.from("two_clusters").shapeless(gemCluster(9), 1, gemCluster(4), gemCluster(5));
        recipes.from("three_clusters").shapeless(gemCluster(9), 1, gemCluster(3), gemCluster(3), gemCluster(3));
        recipes.around("chunk_of_coralium", gemCluster(LARGEST_GEM_CLUSTER), "abyssal_stone");
    }

    private static String gemCluster(int size) {
        return "coralium_gem_cluster_" + size;
    }

    private static void shadow(Recipes recipes) {
        recipes.square("shadow_shard", 1, "shadow_fragment");
        recipes.square("shadow_gem", 1, "shadow_shard");
        recipes.split("shadow_fragment", 4, "shadow_shard");
        recipes.from("shadow_gem").split("shadow_shard", 4, "shadow_gem");
        recipes.cross("shard_of_oblivion", "shadow_gem", "transmutation_gem");
    }

    private static void crafted(Recipes recipes) {
        recipes.shaped("coralium_plate", keys('#', "refined_coralium_ingot", '%', "coralium_pearl"),
            "#%#", "#%#", "#%#");
        recipes.shaped("dread_cloth", keys('#', "minecraft:string", '%', "dread_fragment", '&', "minecraft:leather"),
            "#%#", "%&%", "#%#");
        recipes.from("fragments_in_corners").shaped("dread_cloth",
            keys('#', "dread_fragment", '%', "minecraft:string", '&', "minecraft:leather"), "#%#", "%&%", "#%#");
        recipes.around("dreadium_plate", "dreadium_ingot", "dread_cloth");
        recipes.shapeless("life_crystal", 1, "crystal_carbon", "crystal_hydrogen", "crystal_nitrogen", "crystal_oxygen",
            "crystal_phosphorus", "crystal_sulfur");
        recipes.around("ethaxium_ingot", "ethaxium_brick", "life_crystal");
        recipes.from("oblivion_catalyst").cross("ethaxium_ingot", "ethaxium_brick", "oblivion_catalyst");
        recipes.shaped("carbon_cluster", keys('#', "crystal_carbon"), "###", "# #", "###");
        recipes.around("dense_carbon_cluster", "carbon_cluster", "minecraft:obsidian");
        recipes.cross("coin", "minecraft:flint", "#c:ingots/iron");
        recipes.shaped("minecraft:gunpowder", 4,
            keys('#', "#c:dusts/saltpeter", '%', "#c:dusts/sulfur", '&', "minecraft:charcoal"), "#%#", "#&#", "###");
        String iron = "#c:ingots/iron";
        recipes.shapeless("liquid_antimatter_bucket", 1, "minecraft:lava_bucket", "minecraft:milk_bucket", "minecraft:water_bucket",
            "liquid_coralium_bucket", iron, iron, iron, iron, iron);
    }

    private static void smelted(Recipes recipes) {
        recipes.from("ore").smelting("#c:ores/abyssalnite", "abyssalnite_ingot", 3.0F);
        recipes.from("dreaded_ore").smelting("dreaded_abyssalnite_ore", "abyssalnite_ingot", 3.0F);
        recipes.from("ore").smelting("#c:ores/coralium", "coralium_gem", 3.0F);
        recipes.from("ore").smelting("pearlescent_coralium_ore", "coralium_pearl", 3.0F);
        recipes.from("infused_stone").smelting("coralium_infused_stone", "coralium_pearl", 3.0F);
        recipes.from("ore").smelting("liquified_coralium_ore", "refined_coralium_ingot", 3.0F);
        recipes.from("chunk").smelting("chunk_of_abyssalnite", "abyssalnite_ingot", 3.0F);
        recipes.from("dreaded_chunk").smelting("dreaded_chunk_of_abyssalnite", "abyssalnite_ingot", 3.0F);
        recipes.from("chunk").smelting("chunk_of_coralium", "refined_coralium_ingot", 2, 3.0F);
        recipes.from("ore").smelting("#c:ores/saltpeter", "nitre", 1.0F);
        recipes.from("abyssal_ore").smelting("abyssal_iron_ore", "minecraft:iron_ingot", 0.7F);
        recipes.from("abyssal_ore").smelting("abyssal_copper_ore", "minecraft:copper_ingot", 0.7F);
        recipes.from("ore").smelting("abyssal_tin_ore", "tin_ingot", 0.7F);
        recipes.from("abyssal_ore").smelting("abyssal_gold_ore", "minecraft:gold_ingot", 1.0F);
        recipes.from("abyssal_ore").smelting("abyssal_diamond_ore", "minecraft:diamond", 1.0F);
        recipes.from("coin").smelting("#coins", "minecraft:iron_nugget", 4, 0.5F);
        for (String log : new String[] {"darklands_oak_log", "dreadwood_log", "dead_tree_log"}) {
            recipes.from(log).smelting(log, "minecraft:charcoal", 1.0F);
        }
    }
}
