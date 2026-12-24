package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;

/** A tapering spire of the configured block. */
public class StalagmiteFeature extends Feature<BlockStateConfiguration> {

    public StalagmiteFeature(Codec<BlockStateConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
        if (context.config().state.is(BaseBlocks.DREADSTONE.get())
            && !ACConfig.generateDreadlandsStalagmite.get()) {
            return false;
        }
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        BlockState state = context.config().state;
        int height = 5 + random.nextInt(8);
        for (int y = 0; y < height; y++) {
            int radius = (int) Math.round((1.0 - (double) y / height) * 2.0);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius + radius) {
                        level.setBlock(origin.offset(dx, y, dz), state, 2);
                    }
                }
            }
        }
        return true;
    }
}
