package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** The dead trees of the Abyssal Wasteland. */
public final class DeadTreeFeature extends Feature<NoneFeatureConfiguration> {

    /** Lower than this, a tree would stand in a lake of coralium. */
    private static final int LOWEST = 55;

    public DeadTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return context.origin().getY() >= LOWEST
            && BranchedTree.dead().place(context.level(), context.origin(), context.random());
    }
}
