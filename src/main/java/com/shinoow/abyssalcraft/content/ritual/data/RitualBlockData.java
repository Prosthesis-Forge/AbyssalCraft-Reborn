package com.shinoow.abyssalcraft.content.ritual.data;

import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The tags and the drops of the ritual blocks. */
public final class RitualBlockData {

    private RitualBlockData() {}

    public static void tags(Tags tags) {
        tags.pickaxe(3, "ritual_altar", "ritual_pedestal", "coralium_infused_stone", "odb_core");
        tags.pickaxe(0, "oblivion_deathbomb");
        tags.pickaxe(5, "dreadlands_infused_powerstone");
    }

    public static void loot(BlockLoot loot) {
        loot.other("coralium_infused_stone", "coralium_pearl");
    }
}
