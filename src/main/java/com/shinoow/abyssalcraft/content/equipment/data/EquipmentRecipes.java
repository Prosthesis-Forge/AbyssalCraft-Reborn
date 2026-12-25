package com.shinoow.abyssalcraft.content.equipment.data;

import com.shinoow.abyssalcraft.content.equipment.UpgradeKit;
import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

/** The recipes of the tools, the armor and the weapons. */
public final class EquipmentRecipes {

    private static final String STICK = "#c:rods/wooden";
    private static final String[] TOOLS = {"pickaxe", "axe", "shovel", "hoe", "sword"};
    private static final String[] ARMOR = {"helmet", "chestplate", "leggings", "boots"};

    private EquipmentRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        tools(recipes, "darkstone", "darkstone_cobblestone", STICK);
        for (String metal : new String[] {"abyssalnite", "refined_coralium", "dreadium", "ethaxium"}) {
            tools(recipes, metal, metal + "_ingot", metal.equals("ethaxium") ? "ethaxium_brick" : STICK);
            armor(recipes, metal);
            melted(recipes, metal, metal + "_ingot");
        }
        melted(recipes, "minecraft:leather", "minecraft:leather");
        upgradeKits(recipes);
        platedCoralium(recipes);
        samurai(recipes);
        recipes.shaped("coralium_longbow", keys('#', "refined_coralium_ingot", '%', "minecraft:string", '&',
            "coralium_pearl", '@', "minecraft:bow"), " #%", "&@%", " #%");
    }

    private static void tools(Recipes recipes, String metal, String material, String handle) {
        var keys = keys('#', material, '%', handle);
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

    private static void upgradeKits(Recipes recipes) {
        String lower = null;
        for (UpgradeKit kit : UpgradeKit.values()) {
            String material = kit.material();
            if (lower == null) {
                recipes.shapeless(kit.id(), 4, "#minecraft:planks", material, material, "minecraft:string", "minecraft:flint");
            } else {
                recipes.shapeless(kit.id(), 1, lower, material, material, UpgradeKit.values()[kit.ordinal() - 1].id());
            }
            lower = material;
            for (String tool : TOOLS) upgraded(recipes, kit, tool);
            if (kit.fitsArmor()) {
                for (String piece : ARMOR) upgraded(recipes, kit, piece);
            }
        }
    }

    private static void upgraded(Recipes recipes, UpgradeKit kit, String piece) {
        String from = kit.from() + "_" + piece;
        recipes.from(kit.id()).upgrading(from).shapeless(kit.to() + "_" + piece, 1, from, kit.id());
    }

    /** A piece of armor melts down to one of its material. */
    private static void melted(Recipes recipes, String armor, String material) {
        for (String piece : ARMOR) {
            recipes.from(piece).smelting(armor + "_" + piece, material, 0.1F);
        }
    }

    private static void platedCoralium(Recipes recipes) {
        String ingot = "refined_coralium_ingot";
        String plate = "coralium_plate";
        recipes.upgrading("refined_coralium_helmet").shaped("plated_coralium_helmet",
            keys('#', "coralium_pearl", '%', plate, '&', "refined_coralium_helmet", '@', ingot), "#%#", "%&%", "@@@");
        recipes.upgrading("refined_coralium_chestplate").shaped("plated_coralium_chestplate",
            keys('#', plate, '%', ingot, '&', "refined_coralium_chestplate"), "# #", "%&%", "%#%");
        recipes.upgrading("refined_coralium_leggings").shaped("plated_coralium_leggings",
            keys('#', plate, '%', "refined_coralium_leggings", '&', ingot), "#%#", "& &", "& &");
        recipes.upgrading("refined_coralium_boots").shaped("plated_coralium_boots", keys('#', ingot, '%', plate, '&', "refined_coralium_boots"), "# #", "%&%");
    }

    private static void samurai(Recipes recipes) {
        String ingot = "dreadium_ingot";
        String plate = "dreadium_plate";
        String cloth = "dread_cloth";
        String planks = "dreadwood_planks";
        recipes.upgrading("dreadium_helmet").shaped("dreadium_samurai_helmet", keys('#', ingot, '%', plate, '&', "dreadium_helmet"), " # ", "%&%");
        recipes.upgrading("dreadium_chestplate").shaped("dreadium_samurai_chestplate",
            keys('#', plate, '%', ingot, '&', "dreadium_chestplate", '@', cloth), "#%#", "#&#", "@@@");
        recipes.upgrading("dreadium_leggings").shaped("dreadium_samurai_leggings", keys('#', plate, '%', "dreadium_leggings", '&', cloth), "#%#", "&&&");
        recipes.upgrading("dreadium_boots").shaped("dreadium_samurai_boots", keys('#', cloth, '%', "dreadium_boots", '&', planks), "#%#", "&&&");
        recipes.shaped("dreadium_katana_blade", keys('#', "crystal_dreadium"), "##", "##", "##");
        recipes.shaped("dreadium_katana_hilt", keys('#', ingot, '%', cloth, '&', planks), "###", "%&%", "%&%");
        recipes.shaped("dreadium_katana", keys('#', "dreadium_katana_blade", '%', "dreadium_katana_hilt"), "#", "%");
    }
}
