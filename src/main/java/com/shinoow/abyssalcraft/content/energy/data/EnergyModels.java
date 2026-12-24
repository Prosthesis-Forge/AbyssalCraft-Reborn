package com.shinoow.abyssalcraft.content.energy.data;

import java.util.List;

import net.minecraft.world.level.block.Block;

import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.EnergyPedestalBlock;
import com.shinoow.abyssalcraft.core.datagen.BlockModels;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The models of the blocks that hold Potential Energy and of the charms. */
public final class EnergyModels {

    /** The stone of each upgrade, in the order of the block lists; the first block of a list has none. */
    private static final List<String> STONES =
        List.of("minecraft:block/stone", "abyssal_stone", "dreadstone", "omothol_stone");
    private static final List<String> DEITIES =
        List.of("cthulhu", "hastur", "jzahar", "azathoth", "nyarlathotep", "yogsothoth", "shubniggurath");
    private static final List<String> AMPLIFIERS = List.of("range", "duration", "power");

    private EnergyModels() {}

    public static void generate(Datagen.Sink sink) {
        BlockModels models = new BlockModels(sink);
        models.shapedCutout(EnergyBlocks.ENERGY_COLLECTORS.get(0).get(), "energy_collector",
            "2", "energycollector", "3", "energy_glow", "particle", "monolith_stone", "side", "monolith_stone");
        models.shapedCutout(EnergyBlocks.ENERGY_CONTAINERS.get(0).get(), "energy_container",
            "0", "monolith_stone", "2", "energycontainer", "3", "energy_glow", "particle", "monolith_stone");
        models.pointing(EnergyBlocks.ENERGY_RELAYS.get(0).get(), "energy_relay",
            "0", "monolith_stone", "2", "energy_glow", "particle", "monolith_stone");
        models.either(EnergyBlocks.ENERGY_PEDESTALS.get(0).get(), EnergyPedestalBlock.TILTED,
            Datagen.id("block/energy_pedestal"), Datagen.id("block/energy_pedestal_tilted"));
        models.shared(EnergyBlocks.SACRIFICIAL_ALTARS.get(0).get(), "sacrificial_altar");
        for (int tier = 1; tier <= STONES.size(); tier++) tier(models, tier, STONES.get(tier - 1));

        models.shapedCutout(EnergyBlocks.ENERGY_DEPOSITIONER.get(), "energy_depositioner",
            "0", "monolith_stone", "1", "shoggoth_ooze", "2", "energydepositioner", "particle", "monolith_stone");
        models.shaped(EnergyBlocks.IDOL_OF_FADING.get(), "deco_statue", "all", "monolith_stone", "particle", "monolith_stone");
        models.shaped(EnergyBlocks.MONOLITH_PILLAR.get(), "deco_statue", "all", "monolith_pillar", "particle", "monolith_pillar");
        models.cubeWithoutItem(EnergyBlocks.PLACE_OF_POWER_BASE.get(), "multi_block");

        charm(sink, "charm", "ritualcharm", null);
        for (String amplifier : AMPLIFIERS) charm(sink, "charm_" + amplifier, "ritualcharm", amplifier);
        for (String deity : DEITIES) {
            charm(sink, deity + "charm", "charm", deity);
            for (String amplifier : AMPLIFIERS) charm(sink, deity + "charm_" + amplifier, "charm", deity);
        }
    }

    private static void tier(BlockModels models, int tier, String stone) {
        models.shapedCutout(EnergyBlocks.ENERGY_COLLECTORS.get(tier).get(), "tiered_energy_collector",
            "2", "energycollector", "3", "energy_glow", "4", stone, "5", "energy_trim",
            "particle", "monolith_stone", "side", "monolith_stone");
        models.shapedCutout(EnergyBlocks.ENERGY_CONTAINERS.get(tier).get(), "tiered_energy_container",
            "0", "monolith_stone", "2", "energycontainer", "3", "energy_glow", "4", "energy_trim", "5", stone,
            "particle", "monolith_stone");
        models.pointing(EnergyBlocks.ENERGY_RELAYS.get(tier).get(), "tiered_energy_relay",
            "0", "monolith_stone", "2", "energy_glow", "3", "energy_trim", "4", stone, "particle", "monolith_stone");
        models.shaped(EnergyBlocks.SACRIFICIAL_ALTARS.get(tier).get(), "tiered_sacrificial_altar", "host", stone);
        Block pedestal = EnergyBlocks.ENERGY_PEDESTALS.get(tier).get();
        String name = BlockModels.name(pedestal);
        models.either(pedestal, EnergyPedestalBlock.TILTED,
            models.model(name, "tiered_energy_pedestal", "2", stone),
            models.model(name + "_tilted", "tiered_energy_pedestal_tilted", "2", stone));
    }

    private static void charm(Datagen.Sink sink, String id, String base, String symbol) {
        var textures = Json.object("layer0", Datagen.id("item/charms/" + base));
        if (symbol != null) textures.addProperty("layer1", Datagen.id("item/charms/" + symbol));
        sink.json(Datagen.Kind.MODEL, "item/" + id, Json.object("parent", "minecraft:item/generated", "textures", textures));
    }
}
