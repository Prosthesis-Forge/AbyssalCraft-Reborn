package com.shinoow.abyssalcraft.content.world.density;

import com.shinoow.abyssalcraft.core.config.ACConfig;

/** Raises the terrain when the option for amplified worlds is on. */
public final class ConfigurableAmplifiedOffset {

    public static final double RANGE = 1.6D;

    private ConfigurableAmplifiedOffset() {}

    public static double at(int x, int y, int z) {
        if (!ACConfig.useAmplifiedWorldType.get()) return 0.0D;
        double broad = Math.sin(x / 96.0D) + Math.cos(z / 96.0D);
        double detail = Math.sin((x + z) / 32.0D) * 0.35D;
        return (broad + detail) * 0.65D;
    }
}
