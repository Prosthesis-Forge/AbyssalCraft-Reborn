package com.shinoow.abyssalcraft.content.data;

import com.shinoow.abyssalcraft.content.building.data.BuildingBlockData;
import com.shinoow.abyssalcraft.content.building.data.BuildingModels;
import com.shinoow.abyssalcraft.content.building.data.BuildingRecipes;
import com.shinoow.abyssalcraft.content.creature.DungeonMobs;
import com.shinoow.abyssalcraft.content.creature.data.CreatureBlockData;
import com.shinoow.abyssalcraft.content.creature.data.CreatureLoot;
import com.shinoow.abyssalcraft.content.energy.data.EnergyBlockData;
import com.shinoow.abyssalcraft.content.energy.data.EnergyModels;
import com.shinoow.abyssalcraft.content.energy.data.EnergyRecipes;
import com.shinoow.abyssalcraft.content.equipment.data.EnchantmentData;
import com.shinoow.abyssalcraft.content.equipment.data.EquipmentRecipes;
import com.shinoow.abyssalcraft.content.equipment.data.EquipmentTags;
import com.shinoow.abyssalcraft.content.food.data.FoodData;
import com.shinoow.abyssalcraft.content.guide.data.BookData;
import com.shinoow.abyssalcraft.content.knowledge.data.KnowledgeRecipes;
import com.shinoow.abyssalcraft.content.knowledge.data.ResearchAdvancementData;
import com.shinoow.abyssalcraft.content.knowledge.data.ResearchTags;
import com.shinoow.abyssalcraft.content.machine.data.MachineBlockData;
import com.shinoow.abyssalcraft.content.machine.data.MachineRecipes;
import com.shinoow.abyssalcraft.content.material.FurnaceFuels;
import com.shinoow.abyssalcraft.content.material.data.MaterialBlockData;
import com.shinoow.abyssalcraft.content.material.data.MaterialRecipes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.ritual.data.RitualBlockData;
import com.shinoow.abyssalcraft.content.ritual.data.RitualModels;
import com.shinoow.abyssalcraft.content.ritual.data.RitualRecipes;
import com.shinoow.abyssalcraft.content.tablet.data.TabletRecipes;
import com.shinoow.abyssalcraft.content.transfer.data.TransferBlockData;
import com.shinoow.abyssalcraft.content.world.data.BiomeContents;
import com.shinoow.abyssalcraft.content.world.data.VanillaChestLoot;
import com.shinoow.abyssalcraft.content.world.data.WorldBlockData;
import com.shinoow.abyssalcraft.content.world.data.WorldRecipes;
import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.BlockModels;
import com.shinoow.abyssalcraft.core.datagen.Tags;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.creature.DungeonMobCompat;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import com.shinoow.abyssalcraft.platform.fluid.ModFluid;
import com.shinoow.abyssalcraft.platform.item.FurnaceFuelCompat;
import com.shinoow.abyssalcraft.platform.plague.PotionBrewingCompat;

/** Every generated data file of the mod, by the module that owns it. */
public final class ModData {

    private ModData() {}

    public static void register() {
        Datagen.add("Models", ModData::models);
        Datagen.add("Tags", ModData::tags);
        Datagen.add("Enchantments", EnchantmentData::write);
        Datagen.add("Block loot", ModData::blockLoot);
        Datagen.add("Creature loot", CreatureLoot::write);
        Datagen.add("Dungeon creatures", sink -> DungeonMobCompat.write(sink, DungeonMobs.WEIGHTS));
        Datagen.add("Chest loot", VanillaChestLoot::write);
        Datagen.add("Recipes", ModData::recipes);
        Datagen.add("Biome contents", BiomeContents::write);
        Datagen.add("Progress tree", ProgressTree::write);
        Datagen.add("Research", ResearchAdvancementData::write);
        if (Platform.HAS_PATCHOULI) Datagen.add("Necronomicon", BookData::write);
    }

    private static void models(Datagen.Sink sink) {
        BlockModels models = new BlockModels(sink);
        MaterialBlockData.models(models);
        WorldBlockData.models(models);
        RitualModels.write(models);
        BuildingModels.generate(sink);
        EnergyModels.generate(sink);
        ItemModelData.write(sink);
    }

    private static void tags(Datagen.Sink sink) {
        Tags tags = new Tags();
        BuildingBlockData.tags(tags);
        MaterialBlockData.tags(tags);
        CreatureBlockData.tags(tags);
        MachineBlockData.tags(tags);
        TransferBlockData.tags(tags);
        EnergyBlockData.tags(tags);
        RitualBlockData.tags(tags);
        WorldBlockData.tags(tags);
        EquipmentTags.write(tags);
        FoodData.tags(tags);
        ResearchTags.write(tags);
        Datagen.tillable().ifPresent(tag -> tags.block(tag, "dreadlands_dirt", "dreadlands_grass"));
        Datagen.swimmable().forEach(tag -> tags.fluid(tag, ModFluid.FLUIDS.names()));
        tags.write(sink);
    }

    private static void blockLoot(Datagen.Sink sink) {
        BlockLoot loot = new BlockLoot(sink);
        BuildingBlockData.loot(loot);
        MaterialBlockData.loot(loot);
        CreatureBlockData.loot(loot);
        RitualBlockData.loot(loot);
        WorldBlockData.loot(loot);
        loot.remaining();
    }

    private static void recipes(Datagen.Sink sink) {
        MaterialRecipes.write(sink);
        BuildingRecipes.write(sink);
        EquipmentRecipes.write(sink);
        FoodData.recipes(sink);
        KnowledgeRecipes.write(sink);
        TabletRecipes.write(sink);
        MachineRecipes.write(sink);
        EnergyRecipes.write(sink);
        RitualRecipes.write(sink);
        WorldRecipes.write(sink);
        PotionBrewingCompat.write(sink, ACEffects.BREWING);
        FurnaceFuelCompat.write(sink, FurnaceFuels.all());
    }
}
