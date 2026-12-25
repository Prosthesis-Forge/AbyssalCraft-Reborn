package com.shinoow.abyssalcraft.content.spell;

/** How good a scroll is. A scroll carries every spell that asks for this quality or less. */
public enum ScrollType {
    BASIC,
    LESSER,
    MODERATE,
    GREATER,
    UNIQUE;

    public int quality() {
        return ordinal();
    }

    public boolean carries(ScrollType wanted) {
        return compareTo(wanted) >= 0;
    }
}
