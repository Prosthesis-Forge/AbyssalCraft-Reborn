package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record CoraliumOreConfiguration(int attemptDivisor, int yOffset,
                                       boolean replaceExistingOres) implements FeatureConfiguration {

    public static final Codec<CoraliumOreConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("attempt_divisor", 1)
            .forGetter(CoraliumOreConfiguration::attemptDivisor),
        Codec.INT.optionalFieldOf("y_offset", 0).forGetter(CoraliumOreConfiguration::yOffset),
        Codec.BOOL.optionalFieldOf("replace_existing_ores", false)
            .forGetter(CoraliumOreConfiguration::replaceExistingOres)
    ).apply(instance, CoraliumOreConfiguration::new));
}