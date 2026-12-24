package com.shinoow.abyssalcraft.core.energy;

/** A collector/statue is tied to a deity; energy manipulation can be limited to matching deities. */
public enum DeityType {
    CTHULHU("Cthulhu"),
    HASTUR("Hastur"),
    JZAHAR("J'zahar"),
    AZATHOTH("Azathoth"),
    NYARLATHOTEP("Nyarlathotep"),
    SHUBNIGGURATH("Shub-Niggurath"),
    YOGSOTHOTH("Yog-Sothoth");

    private final String displayName;

    DeityType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
