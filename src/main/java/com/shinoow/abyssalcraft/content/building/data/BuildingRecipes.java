package com.shinoow.abyssalcraft.content.building.data;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

/** The recipes of the stones, bricks and woods, and of what is built from them. */
public final class BuildingRecipes {

    private static final float SMELTING_EXPERIENCE = 0.1F;

    private BuildingRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        stones(recipes);
        cobblestones(recipes);
        woods(recipes);
        statues(recipes);
    }

    private static void stones(Recipes recipes) {
        for (String stone : new String[] {"darkstone", "abyssal_stone", "dreadstone", "elysian_stone"}) {
            String brick = stone + "_brick";
            recipes.square(brick, 4, stone);
            bricks(recipes, brick, brick);
        }
        for (String stone : new String[] {"darkstone", "abyssal_stone", "coralium_stone"}) {
            recipes.split(stone + "_button", 1, stone);
            recipes.pressurePlate(stone + "_pressure_plate", stone);
        }
        recipes.slab("darkstone_slab", "darkstone");
        recipes.shaped("glowing_darkstone_bricks", 4,
            keys('#', "darkstone_brick", '%', "minecraft:diamond", '&', "minecraft:obsidian", '@', "minecraft:glowstone"),
            "#%#", "&@&", "#&#");

        recipes.smelting("coralium_stone", "coralium_brick", SMELTING_EXPERIENCE);
        recipes.square("coralium_stone_brick", 1, "coralium_brick");
        bricks(recipes, "coralium_stone_brick", "coralium_stone_brick");

        recipes.smelting("ethaxium", "ethaxium_brick", 0.2F);
        recipes.square("ethaxium_bricks", 1, "ethaxium_brick");
        bricks(recipes, "ethaxium_bricks", "ethaxium_brick");
        recipes.shaped("ethaxium_pillar", 2, keys('#', "ethaxium_bricks", '%', "ethaxium"), "#%", "#%");

        recipes.shaped("dark_ethaxium_brick", keys('#', "omothol_stone", '%', "ethaxium"), "#%", "#%");
        bricks(recipes, "dark_ethaxium_brick", "dark_ethaxium_brick");
        recipes.shaped("dark_ethaxium_pillar", 2, keys('#', "dark_ethaxium_brick", '%', "omothol_stone"), "#%", "#%");

        recipes.smelting("abyssal_sand", "abyssal_sand_glass", SMELTING_EXPERIENCE);
    }

    /** What a brick block makes. {@code name} is the brick in the ids of its slab, stairs and fence. */
    private static void bricks(Recipes recipes, String block, String name) {
        recipes.slab(name + "_slab", block);
        recipes.stairs(name + "_stairs", block);
        recipes.wall(name + "_fence", block);
        recipes.chiseled("chiseled_" + name, name + "_slab");
        recipes.smelting(block, "cracked_" + name, SMELTING_EXPERIENCE);
    }

    private static void cobblestones(Recipes recipes) {
        for (String stone : new String[] {"darkstone", "abyssal_stone", "dreadstone", "elysian_stone", "coralium_stone"}) {
            String cobblestone = stone.replace("_stone", "") + "_cobblestone";
            recipes.slab(cobblestone + "_slab", cobblestone);
            recipes.stairs(cobblestone + "_stairs", cobblestone);
            recipes.wall(cobblestone + "_wall", cobblestone);
            recipes.smelting(cobblestone, stone, SMELTING_EXPERIENCE);
        }
    }

    private static void woods(Recipes recipes) {
        for (String wood : new String[] {"darklands_oak", "dreadwood"}) {
            String planks = wood + "_planks";
            recipes.split(planks, 4, wood + "_log");
            recipes.slab(wood + "_slab", planks);
            recipes.stairs(wood + "_stairs", planks);
            recipes.split(wood + "_button", 1, planks);
            recipes.pressurePlate(wood + "_pressure_plate", planks);
            recipes.door(wood + "_door", planks);
            recipes.shaped(wood + "_fence", 3, keys('#', planks, '%', "#c:rods/wooden"), "#%#", "#%#");
            recipes.shaped(wood + "_fence_gate", keys('#', "#c:rods/wooden", '%', planks), "#%#", "#%#");
        }
    }

    private static void statues(Recipes recipes) {
        statue(recipes, "cthulhu", "cyan");
        statue(recipes, "hastur", "yellow");
        statue(recipes, "jzahar", "gray");
        statue(recipes, "azathoth", "purple");
        statue(recipes, "nyarlathotep", "blue");
        statue(recipes, "yog_sothoth", "orange");
        statue(recipes, "shub_niggurath", "black");
    }

    private static void statue(Recipes recipes, String deity, String dye) {
        recipes.shapeless("decorative_" + deity + "_statue", 1, "monolith_stone", "minecraft:clay_ball", "#c:dyes/" + dye);
    }
}
