package com.shinoow.abyssalcraft.content.food.data;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.core.datagen.Tags;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

/** The recipes of the food, the antidotes, the skins and the other consumables, and the tag of cooked fish. */
public final class FoodData {

    private static final String COOKED_FISH = "c:foods/cooked_fish";

    private FoodData() {}

    public static void tags(Tags tags) {
        tags.item(COOKED_FISH, "minecraft:cooked_cod", "minecraft:cooked_salmon");
    }

    public static void recipes(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        recipes.smelting("generic_meat", "cooked_generic_meat", 0.35F);
        recipes.smelting("minecraft:egg", "fried_egg", 0.0F);
        recipes.shaped("iron_plate", 2, keys('#', "minecraft:iron_ingot"), "#", "#");
        recipes.around("washcloth", "minecraft:cobweb", "#minecraft:wool");
        recipes.from("dirty_plate").shapeless("iron_plate", 1, "dirty_plate", "washcloth");
        recipes.shapeless("mre", 1, "iron_plate", "minecraft:carrot", "minecraft:potato", "minecraft:cooked_beef");
        recipes.shapeless("pork_on_a_plate", 1, "iron_plate", "minecraft:cooked_porkchop");
        recipes.shapeless("chicken_on_a_plate", 1, "iron_plate", "minecraft:cooked_chicken");
        recipes.shapeless("fish_on_a_plate", 1, "iron_plate", "#" + COOKED_FISH);
        recipes.shapeless("fried_egg_on_a_plate", 1, "iron_plate", "fried_egg");
        recipes.shapeless("beef_on_a_plate", 1, "iron_plate", "minecraft:cooked_beef");
        recipes.shapeless("coralium_antidote", 1, Datagen.WATER_BOTTLE, "wastelands_thorn", "coralium_plagued_flesh",
            "abyssal_shoggoth_flesh");
        recipes.shapeless("dread_antidote", 1, Datagen.WATER_BOTTLE, "dreadwood_sapling", "dread_fragment",
            "dreaded_shoggoth_flesh");
        recipes.around("skin_of_the_abyssal_wasteland", "coralium_plagued_flesh", "abyssal_wasteland_essence");
        recipes.around("skin_of_the_dreadlands", "dread_fragment", "dreadlands_essence");
        recipes.around("skin_of_omothol", "omothol_ghoul_flesh", "omothol_essence");
        recipes.shaped("powerstone_tracker", 4, keys('#', "coralium_gem", '%', "minecraft:ender_eye"), "###", "#%#", "###");
    }
}
