package com.shinoow.abyssalcraft.content.energy.data;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The recipes of the energy blocks and the charms, on the crafting table and on the anvil. */
public final class EnergyRecipes {

    private static final String[] CHARMS = {"charm", "cthulhucharm", "hasturcharm", "jzaharcharm", "azathothcharm",
        "nyarlathotepcharm", "yogsothothcharm", "shubniggurathcharm"};
    /** The tiers above the basic one, from low to high. */
    private static final String[] TIERS = {"overworld", "abyssal_wasteland", "dreadlands", "omothol"};
    private static final int ANVIL_LEVELS = 1;

    private EnergyRecipes() {}

    public static void write(Datagen.Sink sink) {
        crafted(new Recipes(sink));
        for (String charm : CHARMS) {
            amplified(sink, charm, "range", "minecraft:arrow");
            amplified(sink, charm, "duration", "minecraft:redstone");
            amplified(sink, charm, "power", "minecraft:gunpowder");
        }
        for (String block : new String[] {"energy_pedestal", "energy_collector", "energy_container", "energy_relay",
            "sacrificial_altar"}) {
            upgraded(sink, block);
        }
    }

    private static void crafted(Recipes recipes) {
        recipes.square("monolith_pillar", 1, "monolith_stone");
        recipes.shaped("energypedestal", keys('#', "monolith_stone", '%', "coralium_pearl", '&', "shadow_gem"),
            "#%#", "#&#", "###");
        recipes.around("energycollector", "monolith_stone", "shadow_gem");
        recipes.shaped("energyrelay", keys('#', "monolith_stone", '%', "shadow_shard", '&', "shadow_gem"),
            "##%", "#&#", "##%");
        recipes.shaped("sacrificialaltar", keys('#', "shadow_fragment", '%', "coralium_pearl", '&', "monolith_stone",
            '@', "shadow_gem"), "#%#", "&@&", "&&&");
        recipes.shaped("energydepositioner", keys('#', "monolith_stone", '%', "shadow_gem", '&', "transmutation_gem",
            '@', "energyrelay"), "###", "%&%", "#@#");
        recipes.around("charm", "minecraft:gold_ingot", "minecraft:diamond");
    }

    private static void amplified(Datagen.Sink sink, String charm, String amplifier, String ingredient) {
        String result = charm + "_" + amplifier;
        forged(sink, result, "ritual_charm", charm, ingredient, result);
    }

    /** The ring of a tier raises a block of any lower tier to its own. */
    private static void upgraded(Datagen.Sink sink, String block) {
        List<String> lower = new ArrayList<>(List.of(block.replace("_", "")));
        for (String tier : TIERS) {
            String result = tier + "_" + block;
            for (String from : lower) forged(sink, result + "_from_" + from, "default", from, "ring_" + tier, result);
            lower.add(result);
        }
    }

    private static void forged(Datagen.Sink sink, String id, String kind, String left, String right, String result) {
        sink.json(Datagen.Kind.RECIPE, "anvil/" + id, Json.object("type", "abyssalcraft:anvil_forging",
            "forging_type", kind, "input1", Datagen.ingredient(left), "input2", Datagen.ingredient(right),
            "price", ANVIL_LEVELS, "result", Datagen.result(result, 1)));
    }
}
