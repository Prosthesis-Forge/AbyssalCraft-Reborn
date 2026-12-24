package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import com.shinoow.abyssalcraft.content.world.ModWorldgen;

/** Lets a feature generate only while its option is on. It comes first in a placement, where it costs the least. */
public final class ConfigFilter extends PlacementFilter {

    public static final MapCodec<ConfigFilter> CODEC =
        FeatureOption.CODEC.fieldOf("option").xmap(ConfigFilter::new, filter -> filter.option);

    private final FeatureOption option;

    private ConfigFilter(FeatureOption option) {
        this.option = option;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return option.allows(context.getLevel());
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModWorldgen.CONFIG_FILTER.get();
    }
}
