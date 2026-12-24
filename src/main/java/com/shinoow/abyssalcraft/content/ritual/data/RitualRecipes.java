package com.shinoow.abyssalcraft.content.ritual.data;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The crafting recipes of the ritual blocks and items. */
public final class RitualRecipes {

    private RitualRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        recipes.shaped("coralium_infused_stone", keys('#', "minecraft:stone", '%', "coralium_gem_cluster_3"),
            "###", "%%%", "###");
        recipes.from("one_cluster").around("coralium_infused_stone", "minecraft:stone", "coralium_gem_cluster_9");
        recipes.shaped("staff_of_rending", keys('#', "shadow_shard", '%', "shard_of_oblivion"), " #%", " ##", "#  ");
        recipes.shaped("ring", keys('#', "minecraft:blaze_powder", '%', "minecraft:gold_ingot"), "#%#", "% %", "#%#");
        recipes.shaped("odb_core", keys('#', "abyssalnite_ingot", '%', "minecraft:iron_block", '&',
            "minecraft:iron_ingot", '@', "coralium_pearl"), "#%#", "&@&", "#%#");
        recipes.shaped("oblivion_deathbomb", keys('O', "minecraft:obsidian", 'C', "oblivion_catalyst",
            'L', "liquid_coralium_bucket", 'B', "odb_core", 'A', "liquid_antimatter_bucket"), "OCO", "LBA", "OO ");
    }
}
