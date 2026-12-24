package com.shinoow.abyssalcraft.core.spell;

/** The quality of a scroll. A scroll carries every spell of its own quality or below. */
public enum ScrollType {

    NONE(-1),
    BASIC(0),
    LESSER(1),
    MODERATE(2),
    GREATER(3),
    UNIQUE(4);

    private final int quality;

    ScrollType(int quality) {
        this.quality = quality;
    }

    public int quality() {
        return quality;
    }

    public static ScrollType byQuality(int quality) {
        for (ScrollType type : values()) {
            if (type.quality == quality) {
                return type;
            }
        }
        return NONE;
    }
}
