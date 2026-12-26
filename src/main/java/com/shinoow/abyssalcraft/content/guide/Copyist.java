package com.shinoow.abyssalcraft.content.guide;

import java.util.Locale;

/**
 * Those who copied the Necronomicon one after the other and wrote in its margins. The later they came, the less they are to
 * be believed.
 */
public enum Copyist {
    MONK(0x6A4A1C),
    SURVEYOR(0x24476B),
    PHYSICIAN(0x7C1D1D),
    HEIR(0x4B1B66);

    private final int ink;

    Copyist(int ink) {
        this.ink = ink;
    }

    /** The colour in which the copyist writes. */
    public int ink() {
        return ink;
    }

    /** The name of the copyist in files and language keys. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Copyist of(String id) {
        return valueOf(id.toUpperCase(Locale.ROOT));
    }
}
