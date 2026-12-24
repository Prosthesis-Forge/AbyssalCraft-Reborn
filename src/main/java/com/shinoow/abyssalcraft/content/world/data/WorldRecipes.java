package com.shinoow.abyssalcraft.content.world.data;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

/** The recipes of the portals, the crate and the dread altar. */
public final class WorldRecipes {

    private WorldRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        recipes.shaped("crate", 2, keys('#', "#c:rods/wooden", '%', "#minecraft:planks", '&', "#c:chests/wooden"),
            "#%#", "%&%", "#%#");
        recipes.shaped("gatewaykey", keys('#', "coralium_pearl", '%', "oblivion_catalyst", '&', "minecraft:blaze_rod"),
            " #%", " &#", "&  ");
        recipes.shaped("dread_altar_top", keys('#', "#c:rods/wooden", '%', "minecraft:bucket", '&', "dread_cloth",
            '@', "dreadium_ingot"), "#%#", "&&&", "@@@");
        recipes.shaped("dread_altar_bottom", keys('#', "minecraft:bone", '%', "dread_cloth", '&', "dreadium_ingot",
            '@', "gatewaykeydl", 'T', "dreadstone", '$', "dreaded_shard_of_abyssalnite"), "#%#", "&@&", "T$T");
        recipes.shaped("portal_anchor", keys('#', "monolith_stone", '%', "omothol_stone"), " # ", "#%#");
    }
}
