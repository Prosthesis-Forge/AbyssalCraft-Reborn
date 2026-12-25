package com.shinoow.abyssalcraft.content.equipment;

import java.util.Locale;

/** The kits that raise a tool or a piece of armor to the next material, from the lowest to the highest. */
public enum UpgradeKit {

    COBBLESTONE("minecraft:wooden", "minecraft:stone", "minecraft:cobblestone"),
    IRON("minecraft:stone", "minecraft:iron", "minecraft:iron_ingot"),
    GOLD("minecraft:iron", "minecraft:golden", "minecraft:gold_ingot"),
    DIAMOND("minecraft:golden", "minecraft:diamond", "minecraft:diamond"),
    ABYSSALNITE("minecraft:diamond", "abyssalnite", "abyssalnite_ingot"),
    CORALIUM("abyssalnite", "refined_coralium", "refined_coralium_ingot"),
    DREADIUM("refined_coralium", "dreadium", "dreadium_ingot"),
    ETHAXIUM("dreadium", "ethaxium", "ethaxium_ingot");

    private final String from;
    private final String to;
    private final String material;

    UpgradeKit(String from, String to, String material) {
        this.from = from;
        this.to = to;
        this.material = material;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT) + "_upgrade_kit";
    }

    /** The start of the ids of the equipment that the kit takes. */
    public String from() {
        return from;
    }

    /** The start of the ids of the equipment that the kit makes. */
    public String to() {
        return to;
    }

    /** What the kit is made of. */
    public String material() {
        return material;
    }

    /** There is no armor of wood or stone. */
    public boolean fitsArmor() {
        return compareTo(IRON) > 0;
    }
}
