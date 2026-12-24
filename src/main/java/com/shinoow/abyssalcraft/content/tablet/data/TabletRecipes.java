package com.shinoow.abyssalcraft.content.tablet.data;

import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

/** The recipe of the stone tablet. */
public final class TabletRecipes {

    private TabletRecipes() {}

    public static void write(Datagen.Sink sink) {
        new Recipes(sink).shaped("stone_tablet",
            keys('#', "shadow_shard", '%', "monolith_stone", '&', "shadow_gem"), "#%#", "%&%", "#%#");
    }
}
