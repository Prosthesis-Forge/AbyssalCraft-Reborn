package com.shinoow.abyssalcraft.content.machine.data;

import com.shinoow.abyssalcraft.content.machine.Engravings;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.datagen.Recipes;
import com.shinoow.abyssalcraft.core.datagen.Tags;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import static com.shinoow.abyssalcraft.content.machine.Engravings.coin;
import static com.shinoow.abyssalcraft.content.machine.Engravings.engraving;
import static com.shinoow.abyssalcraft.core.datagen.Recipes.keys;

/** The engravings, and the coins that the engraver stamps with them. */
final class EngraverRecipes {

    private EngraverRecipes() {}

    static void tags(Tags tags) {
        tags.item("engravings", "blank_engraving");
        tags.item("coins", "coin", "#engraved_coins");
        for (String design : Engravings.DESIGNS) {
            tags.item("engravings", engraving(design));
            tags.item("engraved_coins", coin(design));
        }
    }

    static void write(Datagen.Sink sink) {
        Recipes recipes = new Recipes(sink);
        recipes.shaped("engraver", keys('#', "blank_engraving", '%', "minecraft:stone", '&', "minecraft:lever",
            '@', "minecraft:anvil"), "#% ", "#%&", "@% ");
        recipes.around("blank_engraving", "minecraft:smooth_stone_slab", "#c:ingots/iron");
        recipes.shaped(engraving("elder"), keys('#', "blank_engraving", '%', "#c:ingots/ethaxium"), "#", "%");
        String elder = engraving("elder");
        recipes.shapeless(engraving("azathoth"), 1, elder, "overworld_shoggoth_flesh", "abyssal_shoggoth_flesh",
            "dreaded_shoggoth_flesh", "omothol_shoggoth_flesh", "shadow_shoggoth_flesh");
        deity(recipes, "cthulhu", "overworld_shoggoth_flesh");
        deity(recipes, "hastur", "abyssal_shoggoth_flesh");
        deity(recipes, "jzahar", "eldritch_scale");
        deity(recipes, "nyarlathotep", "dreaded_shoggoth_flesh");
        deity(recipes, "yog_sothoth", "omothol_shoggoth_flesh");
        deity(recipes, "shub_niggurath", "shadow_shoggoth_flesh");

        for (String design : Engravings.DESIGNS) stamped(sink, "coin", engraving(design), coin(design), 0.5F);
        stamped(sink, "#engraved_coins", "blank_engraving", "coin", 0.0F);
    }

    private static void deity(Recipes recipes, String design, String material) {
        recipes.shaped(engraving(design), keys('#', engraving("elder"), '%', material), "%#%", "%%%");
    }

    private static void stamped(Datagen.Sink sink, String coin, String engraving, String result, float experience) {
        sink.json(Datagen.Kind.RECIPE, "engraving/" + result, Json.object("type", "abyssalcraft:engraving",
            "input", Datagen.ingredient(coin), "tool", Datagen.ingredient(engraving),
            "result", Datagen.result(result, 1), "experience", experience, "time", 200));
    }
}
