package com.shinoow.abyssalcraft.content.world.feature;

import java.util.Locale;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;

/** The options that switch features off, named like their keys in the configuration. */
public enum FeatureOption implements StringRepresentable {
    GENERATE_ABYSSAL_WASTELAND_PILLARS(() -> ACConfig.generateAbyssalWastelandPillars.get()),
    GENERATE_DREADLANDS_STALAGMITE(() -> ACConfig.generateDreadlandsStalagmite.get()),
    GENERATE_ANTIMATTER_LAKE(() -> ACConfig.generateAntimatterLake.get()),
    GENERATE_CORALIUM_LAKE(() -> ACConfig.generateCoraliumLake.get()),
    GENERATE_CORALIUM_ORE(() -> ACConfig.generateCoraliumOre.get()),
    GENERATE_NITRE_ORE(() -> ACConfig.generateNitreOre.get()),
    GENERATE_ABYSSALNITE_ORE(() -> ACConfig.generateAbyssalniteOre.get()),
    GENERATE_ABYSSAL_CORALIUM_ORE(() -> ACConfig.generateAbyssalCoraliumOre.get()),
    GENERATE_DREADLANDS_ABYSSALNITE_ORE(() -> ACConfig.generateDreadlandsAbyssalniteOre.get()),
    GENERATE_DREADED_ABYSSALNITE_ORE(() -> ACConfig.generateDreadedAbyssalniteOre.get()),
    GENERATE_ABYSSAL_IRON_ORE(() -> ACConfig.generateAbyssalIronOre.get()),
    GENERATE_ABYSSAL_GOLD_ORE(() -> ACConfig.generateAbyssalGoldOre.get()),
    GENERATE_ABYSSAL_DIAMOND_ORE(() -> ACConfig.generateAbyssalDiamondOre.get()),
    GENERATE_ABYSSAL_NITRE_ORE(() -> ACConfig.generateAbyssalNitreOre.get()),
    GENERATE_PEARLESCENT_CORALIUM_ORE(() -> ACConfig.generatePearlescentCoraliumOre.get()),
    GENERATE_LIQUIFIED_CORALIUM_ORE(() -> ACConfig.generateLiquifiedCoraliumOre.get());

    public static final Codec<FeatureOption> CODEC = StringRepresentable.fromEnum(FeatureOption::values);

    private final String key = name().toLowerCase(Locale.ROOT);
    private final boolean ore = key.endsWith("_ore");
    private final Supplier<Boolean> enabled;

    FeatureOption(Supplier<Boolean> enabled) {
        this.enabled = enabled;
    }

    boolean allows(WorldGenLevel level) {
        return enabled.get()
            && !(ore && ComplexConfig.oreGenerationDimensionBlacklist().contains(level.getLevel().dimension().location()));
    }

    @Override
    public String getSerializedName() {
        return key;
    }
}
