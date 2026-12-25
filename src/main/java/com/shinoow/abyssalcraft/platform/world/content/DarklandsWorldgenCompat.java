package com.shinoow.abyssalcraft.platform.world.content;

import com.shinoow.abyssalcraft.content.world.darklands.DarklandsRegion;
import com.shinoow.abyssalcraft.content.world.darklands.DarklandsSurfaceRules;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import terrablender.api.Regions;

import java.util.List;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
*///?}

//? if >=26.4 {
/*import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import terrablender.api.MaterialRuleManager;
*///?} else {
import net.minecraft.world.level.levelgen.SurfaceRules;
import terrablender.api.SurfaceRuleManager;
//?}

public final class DarklandsWorldgenCompat {

    private DarklandsWorldgenCompat() {}

    public static void attach(IEventBus modBus) {
        modBus.addListener(DarklandsWorldgenCompat::setup);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Regions.register(new DarklandsRegion(ACRef.id("darklands_overworld"),
                ACConfig.darklandsRegionWeight.get()));
            addSurfaceRules();
        });
    }

    //? if >=26.4 {
    /*private static void addSurfaceRules() {
        MaterialRuleManager.addRules(MaterialRuleManager.RuleCategory.OVERWORLD, ModInfo.MOD_ID, registries -> {
            HolderGetter<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);
            return DarklandsSurfaceRules.overworld(keys -> MaterialRules.isBiome(biomes, array(keys)));
        });
    }
    *///?} else {
    private static void addSurfaceRules() {
        SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, ModInfo.MOD_ID,
            DarklandsSurfaceRules.overworld(keys -> SurfaceRules.isBiome(array(keys))));
    }
    //?}

    @SuppressWarnings("unchecked")
    private static ResourceKey<Biome>[] array(List<ResourceKey<Biome>> keys) {
        return keys.toArray(ResourceKey[]::new);
    }
}
