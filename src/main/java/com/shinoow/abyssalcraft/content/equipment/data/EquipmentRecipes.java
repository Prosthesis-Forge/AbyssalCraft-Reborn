package com.shinoow.abyssalcraft.content.equipment.data;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The recipes of the tools, the armor and the weapons. */
public final class EquipmentRecipes {

    private static final String STICK = "#c:rods/wooden";

    private EquipmentRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        for (String metal : new String[] {"abyssalnite", "refined_coralium", "dreadium", "ethaxium"}) {
            tools(recipes, metal, metal.equals("ethaxium") ? "ethaxium_brick" : STICK);
            armor(recipes, metal);
            melted(recipes, metal, metal + "_ingot");
        }
        melted(recipes, "minecraft:leather", "minecraft:leather");
        platedCoralium(recipes);
        samurai(recipes);
        recipes.shaped("coralium_longbow", keys('#', "refined_coralium_ingot", '%', "minecraft:string", '&',
            "coralium_pearl", '@', "minecraft:bow"), " #%", "&@%", " #%");
    }

    private static void tools(Recipes recipes, String metal, String handle) {
        var keys = keys('#', metal + "_ingot", '%', handle);
        recipes.shaped(metal + "_sword", keys, "#", "#", "%");
        recipes.shaped(metal + "_pickaxe", keys, "###", " % ", " % ");
        recipes.shaped(metal + "_axe", keys, "##", "#%", " %");
        recipes.shaped(metal + "_shovel", keys, "#", "%", "%");
        recipes.shaped(metal + "_hoe", keys, "##", " %", " %");
    }

    private static void armor(Recipes recipes, String metal) {
        var keys = keys('#', metal + "_ingot");
        recipes.shaped(metal + "_helmet", keys, "###", "# #");
        recipes.shaped(metal + "_chestplate", keys, "# #", "###", "###");
        recipes.shaped(metal + "_leggings", keys, "###", "# #", "# #");
        recipes.shaped(metal + "_boots", keys, "# #", "# #");
    }

    /** A piece of armor melts down to one of its material. */
    private static void melted(Recipes recipes, String armor, String material) {
        for (String piece : new String[] {"helmet", "chestplate", "leggings", "boots"}) {
            recipes.from(piece).smelting(armor + "_" + piece, material, 0.1F);
        }
    }

    private static void platedCoralium(Recipes recipes) {
        String ingot = "refined_coralium_ingot";
        String plate = "coralium_plate";
        recipes.shaped("plated_coralium_helmet",
            keys('#', "coralium_pearl", '%', plate, '&', "refined_coralium_helmet", '@', ingot), "#%#", "%&%", "@@@");
        recipes.shaped("plated_coralium_chestplate",
            keys('#', plate, '%', ingot, '&', "refined_coralium_chestplate"), "# #", "%&%", "%#%");
        recipes.shaped("plated_coralium_leggings",
            keys('#', plate, '%', "refined_coralium_leggings", '&', ingot), "#%#", "& &", "& &");
        recipes.shaped("plated_coralium_boots", keys('#', ingot, '%', plate, '&', "refined_coralium_boots"), "# #", "%&%");
    }

    private static void samurai(Recipes recipes) {
        String ingot = "dreadium_ingot";
        String plate = "dreadium_plate";
        String cloth = "dread_cloth";
        String planks = "dreadwood_planks";
        recipes.shaped("dreadium_samurai_helmet", keys('#', ingot, '%', plate, '&', "dreadium_helmet"), " # ", "%&%");
        recipes.shaped("dreadium_samurai_chestplate",
            keys('#', plate, '%', ingot, '&', "dreadium_chestplate", '@', cloth), "#%#", "#&#", "@@@");
        recipes.shaped("dreadium_samurai_leggings", keys('#', plate, '%', "dreadium_leggings", '&', cloth), "#%#", "&&&");
        recipes.shaped("dreadium_samurai_boots", keys('#', cloth, '%', "dreadium_boots", '&', planks), "#%#", "&&&");
        recipes.shaped("dreadium_katana_blade", keys('#', "crystal_dreadium"), "##", "##", "##");
        recipes.shaped("dreadium_katana_hilt", keys('#', ingot, '%', cloth, '&', planks), "###", "%&%", "%&%");
        recipes.shaped("dreadium_katana", keys('#', "dreadium_katana_blade", '%', "dreadium_katana_hilt"), "#", "%");
    }
}
