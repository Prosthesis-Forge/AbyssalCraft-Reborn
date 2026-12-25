package com.shinoow.abyssalcraft.content.material.data;

import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.BlockModels;
import com.shinoow.abyssalcraft.core.datagen.ItemModels;
import com.shinoow.abyssalcraft.core.datagen.Tags;

import java.util.Set;

/** The tags, the drops and the models of the ores and the crystal clusters, and the tags of the materials. */
public final class MaterialBlockData {

    /** The elements whose crystals do not look like metal. */
    private static final Set<String> GASES = Set.of("hydrogen", "nitrogen", "oxygen", "methane", "nitrate");
    private static final Set<String> COMPOUNDS = Set.of("silica", "alumina", "magnesia", "beryl");
    private static final Set<String> POWDERS = Set.of("carbon", "sulfur", "phosphorus", "redstone", "blaze");

    private static final int CLUSTER_TOOL_LEVEL = 3;

    private MaterialBlockData() {}

    public static void tags(Tags tags) {
        for (OreBlocks.Ore ore : OreBlocks.all()) {
            tags.pickaxe(ore.toolLevel(), ore.id());
            tags.both("c:ores", ore.id());
            if (ore.material() != null) tags.both("c:ores/" + ore.material(), ore.id());
        }
        for (Crystals.Element element : Crystals.ELEMENTS) {
            tags.pickaxe(CLUSTER_TOOL_LEVEL, element.name() + "_crystal_cluster");
        }
        for (String metal : new String[] {"abyssalnite", "refined_coralium", "dreadium", "ethaxium"}) {
            material(tags, "ingots", metal, metal + "_ingot");
            material(tags, "nuggets", metal, metal + "_nugget");
        }
        material(tags, "ingots", "tin", "tin_ingot");
        tags.item("minecraft:beacon_payment_items", "#c:ingots/abyssalnite", "#c:ingots/refined_coralium",
            "#c:ingots/dreadium", "#c:ingots/ethaxium");
        material(tags, "gems", "coralium", "coralium_gem");
        material(tags, "dusts", "saltpeter", "nitre");
        material(tags, "dusts", "sulfur", "sulfur");
    }

    private static void material(Tags tags, String kind, String material, String item) {
        tags.item("c:" + kind + "/" + material, item);
        tags.item("c:" + kind, "#c:" + kind + "/" + material);
    }

    public static void loot(BlockLoot loot) {
        for (OreBlocks.Ore ore : OreBlocks.all()) {
            if (ore.drop() != null) loot.ore(ore.id(), ore.drop().item(), ore.drop().most());
        }
    }

    public static void models(BlockModels models) {
        for (Crystals.Element element : Crystals.ELEMENTS) models.shared(element.cluster().get(), "crystal_cluster");
    }

    public static void models(ItemModels models) {
        for (Crystals.Element element : Crystals.ELEMENTS) {
            String look = GASES.contains(element.name()) ? "_gas" : COMPOUNDS.contains(element.name()) ? "_alloy"
                : POWDERS.contains(element.name()) ? "" : "_metal";
            models.flat("crystal_" + element.name(), "crystal" + look);
            models.flat("crystal_shard_" + element.name(), "crystal_shard" + look);
            models.flat("crystal_fragment_" + element.name(), "crystal_fragment");
            models.tinted("crystal_" + element.name(), "crystal_shard_" + element.name(),
                "crystal_fragment_" + element.name(), element.name() + "_crystal_cluster");
        }
    }
}
