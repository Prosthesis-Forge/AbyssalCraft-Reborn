package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.shinoow.abyssalcraft.content.building.Monolith;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

/** Places a {@link Monolith} of the configured block. */
public class MonolithFeature extends Feature<BlockStateConfiguration> {

    public MonolithFeature(Codec<BlockStateConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
        Monolith.place(context.level(), context.origin(), context.random(), context.config().state);
        return true;
    }
}
