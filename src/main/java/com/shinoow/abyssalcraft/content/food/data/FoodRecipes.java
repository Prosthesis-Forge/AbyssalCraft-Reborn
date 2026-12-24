package com.shinoow.abyssalcraft.content.food.data;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The recipes of the food, the antidotes, the skins and the other consumables. */
public final class FoodRecipes {

    private FoodRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        recipes.smelting("generic_meat", "cooked_generic_meat", 0.35F);
        recipes.shapeless("coralium_antidote", 1, "minecraft:potion", "wastelands_thorn", "coralium_plagued_flesh",
            "abyssal_shoggoth_flesh");
        recipes.shapeless("dread_antidote", 1, "minecraft:potion", "dreadwood_sapling", "dread_fragment",
            "dreaded_shoggoth_flesh");
        recipes.around("skin_of_the_abyssal_wasteland", "coralium_plagued_flesh", "abyssal_wasteland_essence");
        recipes.around("skin_of_the_dreadlands", "dread_fragment", "dreadlands_essence");
        recipes.around("skin_of_omothol", "omothol_ghoul_flesh", "omothol_essence");
        recipes.shaped("powerstone_tracker", 4, keys('#', "coralium_gem", '%', "minecraft:ender_eye"), "###", "#%#", "###");
    }
}
