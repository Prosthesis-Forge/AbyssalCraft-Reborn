package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A short pillar of the configured block. */
public class MiniPillarFeature extends Feature<NoneFeatureConfiguration> {

    public MiniPillarFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        BlockState state = Blocks.GLOWSTONE.defaultBlockState();
        for (int i = 0; i < 4; i++) {
            level.setBlock(origin.above(i), state, 2);
        }
        return true;
    }
}
