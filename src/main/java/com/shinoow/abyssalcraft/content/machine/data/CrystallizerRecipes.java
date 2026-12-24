package com.shinoow.abyssalcraft.content.machine.data;

import com.google.gson.JsonObject;

import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/**
 * What the crystallizer breaks an item down to. Nuggets give a shard, ingots and dusts a crystal, ores two crystals and
 * storage blocks a cluster. Compounds give their elements.
 */
final class CrystallizerRecipes {

    private static final int TICKS = 200;
    /** Metals that other mods may add; their recipes load only when something has the tag. */
    private static final String[] SHARED_METALS = {"iron", "gold", "copper", "tin", "zinc", "aluminium", "magnesium",
        "calcium"};

    private final Datagen.Sink sink;

    private CrystallizerRecipes(Datagen.Sink sink) {
        this.sink = sink;
    }

    static void write(Datagen.Sink sink) {
        CrystallizerRecipes recipes = new CrystallizerRecipes(sink);
        recipes.metals();
        recipes.minerals();
        recipes.compounds();
        recipes.remains();
    }

    private void metals() {
        for (String metal : SHARED_METALS) {
            split("#c:nuggets/" + metal, 0.1F, "1 crystal_shard_" + metal);
            split("#c:ingots/" + metal, 0.1F, "1 crystal_" + metal);
            split("#c:dusts/" + metal, 0.1F, "1 crystal_" + metal);
            split("#c:ores/" + metal, 0.1F, "2 crystal_" + metal);
            split("#c:storage_blocks/" + metal, 0.9F, "1 " + metal + "_crystal_cluster");
        }
        split("#c:nuggets/bronze", 0.1F, "3 crystal_shard_copper", "1 crystal_shard_tin");
        split("#c:ingots/bronze", 0.4F, "3 crystal_copper", "1 crystal_tin");
        split("#c:dusts/bronze", 0.1F, "3 crystal_copper", "1 crystal_tin");
        split("#c:nuggets/brass", 0.1F, "3 crystal_shard_copper", "2 crystal_shard_zinc");
        split("#c:ingots/brass", 0.5F, "3 crystal_copper", "2 crystal_zinc");
        split("#c:dusts/brass", 0.1F, "3 crystal_copper", "2 crystal_zinc");

        metal("abyssalnite", "abyssalnite");
        metal("refined_coralium", "coralium");
        metal("dreadium", "dreadium");
        split("#c:ores/abyssalnite", 0.1F, "2 crystal_abyssalnite");
        split("#c:ores/coralium", 0.1F, "2 crystal_coralium");
        split("dreaded_abyssalnite_ore", 0.2F, "2 crystal_abyssalnite", "2 crystal_dreadium");
        split("chunk_of_abyssalnite", 0.1F, "4 crystal_shard_abyssalnite");
        split("dreaded_chunk_of_abyssalnite", 0.2F, "4 crystal_shard_abyssalnite", "4 crystal_shard_dreadium");
        split("dreaded_shard_of_abyssalnite", 0.2F, "1 crystal_shard_abyssalnite", "4 crystal_shard_dreadium");
        split("liquified_coralium_ore", 0.1F, "1 crystal_coralium");
        split("chunk_of_coralium", 0.1F, "1 crystal_coralium");
        split("coralium_gem", 0.1F, "1 crystal_shard_coralium");
    }

    private void metal(String metal, String element) {
        split(metal + "_nugget", 0.1F, "1 crystal_shard_" + element);
        split(metal + "_ingot", 0.1F, "1 crystal_" + element);
        split("block_of_" + metal, 0.9F, "1 " + element + "_crystal_cluster");
    }

    private void minerals() {
        for (String fuel : new String[] {"minecraft:coal", "minecraft:charcoal", "#c:dusts/coal"}) {
            split(fuel, 0.1F, "1 crystal_carbon");
        }
        split("#c:ores/coal", 0.1F, "2 crystal_carbon");
        split("minecraft:coal_block", 0.9F, "1 carbon_crystal_cluster");
        split("minecraft:redstone", 0.1F, "1 crystal_redstone");
        split("#c:ores/redstone", 0.1F, "2 crystal_redstone");
        split("minecraft:redstone_block", 0.9F, "1 redstone_crystal_cluster");
        split("minecraft:lapis_lazuli", 0.15F, "6 crystal_silica", "4 crystal_sulfur");
        split("#c:ores/lapis", 0.15F, "21 crystal_silica", "8 crystal_potassium");
        split("minecraft:lapis_block", 1.0F, "6 silica_crystal_cluster", "4 sulfur_crystal_cluster");
        split("#c:dusts/saltpeter", 0.1F, "1 crystal_potassium", "1 crystal_nitrate");
        split("#c:ores/saltpeter", 0.1F, "2 crystal_potassium", "2 crystal_nitrate");
        split("#c:dusts/sulfur", 0.1F, "1 crystal_sulfur");
        split("minecraft:stone", 0.1F, "4 crystal_shard_silica", "4 crystal_shard_magnesia");
        split("minecraft:obsidian", 0.1F, "4 crystal_shard_silica", "4 crystal_shard_magnesia");
        split("minecraft:prismarine_shard", 0.1F, "4 crystal_shard_silica", "4 crystal_shard_beryl");
        split("minecraft:prismarine_crystals", 0.1F, "4 crystal_shard_silica", "4 crystal_shard_beryl");
        split("minecraft:prismarine", 0.1F, "16 crystal_shard_silica", "27 crystal_shard_beryl");
        split("minecraft:prismarine_bricks", 0.1F, "4 crystal_silica", "4 crystal_beryl");
        split("minecraft:dark_prismarine", 0.1F, "32 crystal_shard_silica", "32 crystal_shard_beryl");
    }

    private void compounds() {
        compound("silica", "1 silicon", "2 oxygen");
        compound("alumina", "2 aluminium", "3 oxygen");
        compound("magnesia", "1 magnesium", "1 oxygen");
        compound("methane", "1 carbon", "4 hydrogen");
        compound("nitrate", "1 nitrogen", "3 oxygen");
        split("methane", 0.1F, "4 crystal_shard_oxygen", "16 crystal_hydrogen");
        split("minecraft:gunpowder", 0.1F, "16 crystal_shard_nitrate", "4 crystal_shard_sulfur");
        split("minecraft:blaze_powder", 0.1F, "4 crystal_shard_blaze");
        split("minecraft:water_bucket", 0.1F, "12 crystal_hydrogen", "6 crystal_shard_oxygen");
        split("minecraft:potion", 0.1F, "6 crystal_shard_hydrogen", "3 crystal_shard_oxygen");
    }

    /** A crystal of a compound and a shard of it split alike. */
    private void compound(String compound, String first, String second) {
        for (String size : new String[] {"crystal_", "crystal_shard_"}) {
            split(size + compound, 0.1F, first.replace(" ", " " + size), second.replace(" ", " " + size));
        }
    }

    /** Remains of creatures give phosphorus and calcium, and a trace of what tainted them. */
    private void remains() {
        split("minecraft:bone", 0.2F, "4 crystal_shard_calcium");
        split("minecraft:bone_meal", 0.0F, "4 crystal_shard_phosphorus");
        split("minecraft:egg", 0.1F, "4 crystal_shard_calcium", "4 crystal_shard_phosphorus");
        String flesh = "8 crystal_shard_phosphorus";
        split("minecraft:rotten_flesh", 0.1F, flesh);
        split("coralium_plagued_flesh", 0.2F, flesh, "1 crystal_shard_coralium");
        split("coralium_plagued_flesh_on_a_bone", 0.2F, "12 crystal_shard_phosphorus", "4 crystal_shard_coralium");
        split("overworld_shoggoth_flesh", 0.2F, flesh);
        split("abyssal_shoggoth_flesh", 0.2F, flesh, "2 crystal_fragment_coralium");
        split("dreaded_shoggoth_flesh", 0.2F, flesh, "2 crystal_fragment_dreadium");
        split("omothol_shoggoth_flesh", 0.2F, flesh, "2 crystal_fragment_carbon");
        split("shadow_shoggoth_flesh", 0.2F, flesh, "1 shadow_gem");
        split("skin_of_the_abyssal_wasteland", 0.2F, flesh, "1 abyssal_wasteland_essence");
        split("skin_of_the_dreadlands", 0.2F, flesh, "1 dreadlands_essence");
        split("skin_of_omothol", 0.2F, flesh, "1 omothol_essence");
        String ghoulFlesh = "12 crystal_shard_phosphorus";
        split("ghoul_flesh", 0.2F, ghoulFlesh);
        split("abyssal_ghoul_flesh", 0.2F, ghoulFlesh, "1 crystal_shard_coralium");
        split("dreaded_ghoul_flesh", 0.2F, ghoulFlesh, "1 crystal_shard_dreadium");
        split("omothol_ghoul_flesh", 0.2F, ghoulFlesh, "2 crystal_fragment_carbon");
        split("shadow_ghoul_flesh", 0.2F, ghoulFlesh, "1 shadow_shard");
    }

    /** {@code outputs} are one or two amounts of an item, such as {@code "4 crystal_shard_silica"}. */
    private void split(String input, float experience, String... outputs) {
        JsonObject recipe = Json.object("type", "abyssalcraft:crystallization", "input", Datagen.ingredient(input),
            "result", output(outputs[0]), "experience", experience, "time", TICKS);
        if (outputs.length > 1) recipe.add("secondary_result", output(outputs[1]));
        boolean tag = input.startsWith("#");
        sink.json(Datagen.Kind.RECIPE, "crystallization/" + MachineRecipes.path(input),
            tag ? Datagen.whenTagFilled(recipe, input.substring(1)) : recipe);
    }

    private static JsonObject output(String amount) {
        int space = amount.indexOf(' ');
        return Datagen.result(amount.substring(space + 1), Integer.parseInt(amount.substring(0, space)));
    }
}
