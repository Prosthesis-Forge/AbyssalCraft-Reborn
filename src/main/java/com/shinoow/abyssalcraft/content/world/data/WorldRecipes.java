package com.shinoow.abyssalcraft.content.world.data;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The recipes of the portals and the crate. */
public final class WorldRecipes {

    private WorldRecipes() {}

    public static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        recipes.shaped("crate", 2, keys('#', "#c:rods/wooden", '%', "#minecraft:planks", '&', "#c:chests/wooden"),
            "#%#", "%&%", "#%#");
        recipes.shaped("gatewaykey", keys('#', "coralium_pearl", '%', "oblivion_catalyst", '&', "minecraft:blaze_rod"),
            " #%", " &#", "&  ");
        recipes.shaped("portal_anchor", keys('#', "monolith_stone", '%', "omothol_stone"), " # ", "#%#");
    }
}
