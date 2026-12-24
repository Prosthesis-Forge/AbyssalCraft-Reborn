package com.shinoow.abyssalcraft.content.machine.data;

import com.google.gson.JsonObject;
import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

import com.google.gson.JsonArray;

import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The recipes of the machines themselves, and of the transmutator, the materializer and the staff of rending. */
public final class MachineRecipes {

    private static final int TRANSMUTATION_TICKS = 200;

    private MachineRecipes() {}

    public static void write(Datagen.Sink sink) {
        crafted(new Recipes(sink));
        CrystallizerRecipes.write(sink);
        EngraverRecipes.write(sink);
        transmutation(sink);
        materialization(sink);
        rending(sink);
    }

    private static void crafted(Recipes recipes) {
        recipes.shaped("crystallizer", keys('#', "dreadstone_brick", '%', "block_of_dreadium", '&', "minecraft:furnace"),
            "###", "%&%", "###");
        recipes.shaped("transmutator", keys('#', "coralium_brick", '%', "block_of_refined_coralium",
            '&', "transmutation_gem", '@', "liquid_coralium_bucket"), "#%#", "%&%", "#@#");
        recipes.shaped("materializer", keys('#', "ethaxium_bricks", '%', "minecraft:obsidian",
            '&', "block_of_ethaxium", '@', "liquid_antimatter_bucket"), "#%#", "&@&", "#%#");
        recipes.shaped("rending_pedestal", keys('#', "monolith_stone", '%', "shard_of_oblivion", '&', "shadow_gem"),
            "#%#", "#&#", "###");
        recipes.shaped("research_table", keys('#', "minecraft:torch", '%', "minecraft:paper", '&', "minecraft:feather",
            '@', "#minecraft:planks"), "#%&", "@@@", "@ @");
        recipes.shaped("sequential_brewing_stand", 2, keys('#', "minecraft:blaze_rod", '%', "minecraft:brewing_stand",
            '&', "minecraft:hopper"), "###", "%&%", "###");
        recipes.shaped("state_transformer", keys('#', "monolith_stone", '%', "transmutation_gem",
            '&', "#c:chests/wooden"), "###", "#%#", "#&#");
        recipes.shaped("crystalbag_small", keys('#', "minecraft:string", '%', "minecraft:leather",
            '&', "minecraft:gold_ingot"), "#%#", "%&%", "%%%");
        enlarged(recipes, "crystalbag_medium", "skin_of_the_abyssal_wasteland", "crystalbag_small");
        enlarged(recipes, "crystalbag_large", "skin_of_the_dreadlands", "crystalbag_medium");
        enlarged(recipes, "crystalbag_huge", "skin_of_omothol", "crystalbag_large");
    }

    private static void enlarged(Recipes recipes, String bag, String skin, String smaller) {
        recipes.upgrading(smaller).around(bag, skin, smaller);
    }

    private static void transmutation(Datagen.Sink sink) {
        exchanged(sink, "minecraft:stone", "darkstone");
        exchanged(sink, "minecraft:stone_bricks", "darkstone_brick");
        exchanged(sink, "minecraft:cobblestone", "darkstone_cobblestone");
        transmuted(sink, "coralium_stone_brick", "coralium_brick", 4, 0.0F);
        transmuted(sink, "coralium_brick", "coralium_stone", 1, 0.0F);
        transmuted(sink, "ethaxium_brick", "ethaxium", 1, 0.0F);
        transmuted(sink, "dreaded_shard_of_abyssalnite", "dreadium_ingot", 1, 0.2F);
        transmuted(sink, "dense_carbon_cluster", "minecraft:diamond", 1, 0.5F);
        transmuted(sink, "dreadkey", "gatewaykeyjzh", 1, 1.0F);

        transmuted(sink, "anti_beef", "minecraft:cooked_beef", 1, 0.3F);
        transmuted(sink, "anti_pork", "minecraft:cooked_porkchop", 1, 0.3F);
        transmuted(sink, "anti_chicken", "minecraft:cooked_chicken", 1, 0.3F);
        transmuted(sink, "anti_bone", "minecraft:bone", 2, 0.3F);
        transmuted(sink, "rotten_anti_flesh", "minecraft:rotten_flesh", 2, 0.3F);
        transmuted(sink, "anti_spider_eye", "minecraft:spider_eye", 2, 0.3F);
        transmuted(sink, "anti_plagued_flesh", "coralium_plagued_flesh", 2, 0.3F);
        transmuted(sink, "anti_ghoul_flesh", "ghoul_flesh", 2, 0.3F);
        transmuted(sink, "rotten_anti_flesh_on_a_bone", "coralium_plagued_flesh_on_a_bone", 2, 0.3F);

        restored(sink, "abyssalnite", "abyssalnite_ingot");
        restored(sink, "coralium", "refined_coralium_ingot");
        restored(sink, "dreadium", "dreadium_ingot");
        restored(sink, "iron", "minecraft:iron_ingot");
        restored(sink, "gold", "minecraft:gold_ingot");
        restored(sink, "copper", "minecraft:copper_ingot");
        restored(sink, "tin", "tin_ingot");
        restored(sink, "redstone", "minecraft:redstone");
        restored(sink, "blaze", "minecraft:blaze_powder");
        restored(sink, "sulfur", "sulfur");
        restored(sink, "methane", "methane");
        transmuted(sink, "crystal_abyssalnite", "abyssalnite_nugget", 1, 0.1F);
        transmuted(sink, "crystal_coralium", "refined_coralium_nugget", 1, 0.1F);
        transmuted(sink, "crystal_dreadium", "dreadium_nugget", 1, 0.1F);
        transmuted(sink, "crystal_iron", "minecraft:iron_nugget", 1, 0.2F);
        transmuted(sink, "crystal_gold", "minecraft:gold_nugget", 1, 0.2F);
    }

    private static void exchanged(Datagen.Sink sink, String one, String other) {
        transmuted(sink, one, other, 1, 0.0F);
        transmuted(sink, other, one, 1, 0.0F);
    }

    /** A cluster becomes the material of its element again. */
    private static void restored(Datagen.Sink sink, String element, String material) {
        transmuted(sink, element + "_crystal_cluster", material, 1, 0.2F);
    }

    private static void transmuted(Datagen.Sink sink, String input, String result, int count, float experience) {
        sink.json(Datagen.Kind.RECIPE, "transmutation/" + path(input), Json.object("type", "abyssalcraft:transmutation",
            "input", Datagen.ingredient(input), "result", Datagen.result(result, count), "experience", experience,
            "time", TRANSMUTATION_TICKS));
    }

    /** What the materializer makes, each with the crystals that it takes. */
    private static void materialization(Datagen.Sink sink) {
        materialized(sink, "minecraft:coal", "1 carbon");
        materialized(sink, "minecraft:charcoal", "1 carbon");
        materialized(sink, "minecraft:coal_block", "9 carbon");
        materialized(sink, "minecraft:diamond", "64 carbon");
        materialized(sink, "minecraft:iron_ingot", "1 iron");
        materialized(sink, "minecraft:gold_ingot", "1 gold");
        materialized(sink, "minecraft:copper_ingot", "1 copper");
        materialized(sink, "tin_ingot", "1 tin");
        materialized(sink, "minecraft:redstone", "1 redstone");
        materialized(sink, "minecraft:redstone_block", "9 redstone");
        materialized(sink, "minecraft:lapis_lazuli", "6 silica", "4 sulfur");
        materialized(sink, "minecraft:lapis_block", "54 silica", "36 sulfur");
        materialized(sink, "minecraft:blaze_powder", "1 blaze");
        materialized(sink, "minecraft:blaze_rod", "2 blaze");
        materialized(sink, "abyssalnite_ingot", "1 abyssalnite");
        materialized(sink, "refined_coralium_ingot", "1 coralium");
        materialized(sink, "dreadium_ingot", "1 dreadium");
        materialized(sink, "methane", "1 methane");
        materialized(sink, "nitre", "1 potassium", "1 nitrate");
        materialized(sink, "sulfur", "1 sulfur");
        materialized(sink, "dread_fragment", "2 phosphorus", "1 dreadium");

        for (String stone : new String[] {"stone", "granite", "polished_granite", "diorite", "polished_diorite",
            "andesite", "polished_andesite"}) {
            materialized(sink, "minecraft:" + stone, "1 silica", "1 magnesia");
        }
        materialized(sink, "minecraft:coal_ore", "1 silica", "1 magnesia", "1 carbon");
        materialized(sink, "minecraft:iron_ore", "1 silica", "1 magnesia", "1 iron");
        materialized(sink, "minecraft:gold_ore", "1 silica", "1 magnesia", "1 gold");
        materialized(sink, "minecraft:redstone_ore", "1 silica", "1 magnesia", "1 redstone");
        materialized(sink, "minecraft:lapis_ore", "7 silica", "4 sulfur", "1 magnesia");
        materialized(sink, "minecraft:diamond_ore", "1 silica", "1 magnesia", "64 carbon");
        materialized(sink, "coralium_ore", "1 silica", "1 magnesia", "1 coralium");
        materialized(sink, "coralium_infused_stone", "1 silica", "1 magnesia", "2 coralium");
        materialized(sink, "abyssalnite_ore", "1 silica", "1 magnesia", "1 abyssalnite");
        materialized(sink, "nitre_ore", "1 silica", "1 magnesia", "1 potassium", "1 nitrate");

        materialized(sink, "minecraft:prismarine_shard", "1 silica", "1 beryl");
        materialized(sink, "minecraft:prismarine_crystals", "1 silica", "1 beryl");
        materialized(sink, "minecraft:prismarine", "4 silica", "4 beryl");
        materialized(sink, "minecraft:prismarine_bricks", "9 silica", "9 beryl");
        materialized(sink, "minecraft:dark_prismarine", "8 silica", "8 beryl", "1 carbon");
        materialized(sink, "minecraft:sea_lantern", "9 silica", "9 beryl");

        for (String plant : new String[] {"oak_log", "oak_planks", "oak_sapling", "oak_leaves", "vine", "dead_bush"}) {
            materialized(sink, "minecraft:" + plant, "6 carbon", "10 hydrogen", "5 oxygen");
        }
        materialized(sink, "minecraft:sponge", "1 silica", "1 carbon");
        materialized(sink, "minecraft:elytra", "8 carbon", "13 hydrogen", "5 oxygen", "1 nitrogen");

        for (String meat : new String[] {"minecraft:beef", "minecraft:chicken", "minecraft:porkchop", "minecraft:mutton",
            "minecraft:rabbit", "generic_meat"}) {
            materialized(sink, meat, "14 hydrogen", "5 carbon", "6 oxygen", "1 nitrogen");
        }
        materialized(sink, "minecraft:bone", "1 calcium");
        materialized(sink, "minecraft:egg", "1 calcium", "1 phosphorus");
        materialized(sink, "minecraft:leather", "1 phosphorus");
        materialized(sink, "minecraft:rabbit_hide", "1 phosphorus");
        materialized(sink, "minecraft:rabbit_foot", "1 phosphorus", "1 calcium");
        materialized(sink, "minecraft:rotten_flesh", "1 phosphorus");
        materialized(sink, "coralium_plagued_flesh", "1 phosphorus", "1 coralium");
        materialized(sink, "ghoul_flesh", "1 phosphorus");
        materialized(sink, "abyssal_ghoul_flesh", "1 phosphorus", "1 coralium");
        materialized(sink, "dreaded_ghoul_flesh", "1 phosphorus", "1 dreadium");
    }

    /** {@code crystals} are amounts of an element, such as {@code "4 silica"}. */
    private static void materialized(Datagen.Sink sink, String result, String... crystals) {
        JsonArray inputs = new JsonArray();
        for (String crystal : crystals) {
            int space = crystal.indexOf(' ');
            inputs.add(Json.object("ingredient", Datagen.ingredient("crystal_" + crystal.substring(space + 1)),
                "count", Integer.parseInt(crystal.substring(0, space))));
        }
        sink.json(Datagen.Kind.RECIPE, "materialization/" + path(result), Json.object(
            "type", "abyssalcraft:materialization", "inputs", inputs, "result", Datagen.result(result, 1)));
    }

    private static void rending(Datagen.Sink sink) {
        rended(sink, "abyssal", "coralium_plague_carriers", "abyssal_wasteland", 100, "abyssal_wasteland_essence");
        rended(sink, "dread", "dread_plague_carriers", "dreadlands", 100, "dreadlands_essence");
        rended(sink, "omothol", "omothol_dwellers", "omothol", 100, "omothol_essence");
        rended(sink, "shadow", "shadow_creatures", null, 200, "shadow_gem");
    }

    private static void rended(Datagen.Sink sink, String energy, String creatures, String dimension, int amount, String result) {
        JsonObject recipe = Json.object("type", "abyssalcraft:rending", "energy", energy,
            "creatures", Datagen.id(creatures), "amount", amount, "result", Datagen.result(result, 1));
        if (dimension != null) recipe.addProperty("dimension", Datagen.id(dimension));
        sink.json(Datagen.Kind.RECIPE, "rending/" + result, recipe);
    }

    static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
