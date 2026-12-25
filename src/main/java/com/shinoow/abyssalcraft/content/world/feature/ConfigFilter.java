package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.content.ritual.Ritual.Kind;
import com.shinoow.abyssalcraft.content.world.ModWorldgen;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.content.FilterCompat;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * Lets a feature generate only while its option is on, and an ore only in dimensions that may have ores. It comes first in
 * a placement, where it costs the least.
 */
public final class ConfigFilter extends FilterCompat {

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
    protected boolean allows(Level dimension) {
        return enabled.get() && !(ore && ComplexConfig.oreGenerationDimensionBlacklist().contains(ACRef.of(dimension.dimension())));
    }

    @Override
    protected Kind kind() {
        return ModWorldgen.CONFIG_FILTER;
    }
}
