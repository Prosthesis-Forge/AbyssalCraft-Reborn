package com.shinoow.abyssalcraft.content.world.feature;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import com.shinoow.abyssalcraft.content.world.ModWorldgen;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;

/**
 * Lets a feature generate only while its option is on, and an ore only in dimensions that may have ores. It comes first in
 * a placement, where it costs the least.
 */
public final class ConfigFilter extends PlacementFilter {

    public static final MapCodec<ConfigFilter> CODEC = Codec.STRING.comapFlatMap(
        option -> ACConfig.FEATURES.containsKey(option) ? DataResult.success(new ConfigFilter(option))
            : DataResult.error(() -> "There is no option " + option), filter -> filter.option).fieldOf("option");

    private final String option;
    private final Supplier<Boolean> enabled;
    private final boolean ore;

    private ConfigFilter(String option) {
        this.option = option;
        this.enabled = ACConfig.FEATURES.get(option);
        this.ore = option.endsWith("_ore");
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return enabled.get() && !(ore && ComplexConfig.oreGenerationDimensionBlacklist()
            .contains(context.getLevel().getLevel().dimension().location()));
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModWorldgen.CONFIG_FILTER.get();
    }
}
