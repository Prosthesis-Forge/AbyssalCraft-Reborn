package com.shinoow.abyssalcraft.content.knowledge.data;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The recipes of the Necronomicon and its later tiers. */
public final class KnowledgeRecipes {

    private KnowledgeRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        recipes.shaped("necronomicon",
            keys('#', "minecraft:rotten_flesh", '%', "minecraft:iron_ingot", '&', "minecraft:book"), "##%", "#&#", "##%");
        bound(recipes, "abyssal_wasteland_necronomicon", "skin_of_the_abyssal_wasteland", "necronomicon");
        bound(recipes, "dreadlands_necronomicon", "skin_of_the_dreadlands", "abyssal_wasteland_necronomicon");
        bound(recipes, "omothol_necronomicon", "skin_of_omothol", "dreadlands_necronomicon");
        recipes.upgrading("omothol_necronomicon").shaped("abyssalnomicon", keys('#', "ethaxium_ingot", '%', "essence_of_the_gatekeeper",
            '&', "eldritch_scale", '@', "omothol_necronomicon"), "#%#", "&@&", "#&#");
    }

    /** A book of the tier below, bound in the skin of a dimension. */
    private static void bound(Recipes recipes, String book, String skin, String previous) {
        recipes.upgrading(previous).shaped(book, keys('#', skin, '%', previous), "##", "#%");
    }
}
