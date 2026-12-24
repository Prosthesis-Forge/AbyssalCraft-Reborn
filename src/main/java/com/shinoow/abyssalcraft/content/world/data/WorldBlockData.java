package com.shinoow.abyssalcraft.content.world.data;

import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The tags and the drops of the portal anchors and the blocks of the structures. */
public final class WorldBlockData {

    private WorldBlockData() {}

    public static void tags(Tags tags) {
        tags.pickaxe(0, "portal_anchor", "unchained_portal_anchor", "sealing_lock");
        tags.block("minecraft:mineable/axe", "crate");
    }

    public static void loot(BlockLoot loot) {
        loot.other("portal_anchor", "monolith_stone");
        loot.other("unchained_portal_anchor", "omothol_stone");
    }
}
