package com.shinoow.abyssalcraft.core.energy;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

import java.util.Locale;

/** The Great Old Ones and Outer Gods. */
public enum DeityType {
    CTHULHU,
    HASTUR,
    JZAHAR,
    AZATHOTH,
    NYARLATHOTEP,
    SHUBNIGGURATH,
    YOGSOTHOTH;

    public Component displayName() {
        return Component.translatable("deity.abyssalcraft." + name().toLowerCase(Locale.ROOT));
    }

    public static DeityType random(RandomSource random) {
        return values()[random.nextInt(values().length)];
    }
}
