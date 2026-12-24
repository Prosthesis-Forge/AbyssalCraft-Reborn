package com.shinoow.abyssalcraft.content.world.data;

import com.shinoow.abyssalcraft.content.world.structure.StructureContent;
import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.BlockModels;
import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The models, the tags and the drops of the portal anchors and the blocks of the structures. */
public final class WorldBlockData {

    private WorldBlockData() {}

    public static void models(BlockModels models) {
        models.shared(StructureContent.DREAD_ALTAR_BOTTOM.get(), "dread_altar_bottom");
        models.shared(StructureContent.DREAD_ALTAR_TOP.get(), "dread_altar_top");
        models.shared(StructureContent.HOUSE.get(), "house");
    }

    public static void tags(Tags tags) {
        tags.pickaxe(0, "portal_anchor", "unchained_portal_anchor", "sealing_lock");
        tags.pickaxe(6, "dread_altar_bottom", "dread_altar_top");
        tags.block("minecraft:mineable/axe", "crate", "house");
    }

    public static void loot(BlockLoot loot) {
        loot.other("portal_anchor", "monolith_stone");
        loot.other("unchained_portal_anchor", "omothol_stone");
    }
}
