package com.shinoow.abyssalcraft.platform.recipe;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

//? if forge {
import com.google.gson.JsonElement;
import com.mojang.serialization.DataResult;
import net.minecraft.util.ExtraCodecs;
//?}

/** How ingredients are written, and what fits them. */
public final class IngredientCompat {

    //? if >=26.1 {
    /*public static final Codec<Ingredient> CODEC = Ingredient.CODEC;
    *///?} else if >=1.21 {
    /*public static final Codec<Ingredient> CODEC = Ingredient.CODEC_NONEMPTY;
    *///?} else {
    public static final Codec<Ingredient> CODEC = ExtraCodecs.JSON.flatXmap(IngredientCompat::read,
        ingredient -> DataResult.success(ingredient.toJson()));
    //?}

    private IngredientCompat() {}

    /** One of each item that fits. */
    public static List<ItemStack> examples(Ingredient ingredient) {
        //? if >=26.1 {
        /*return ingredient.items().map(ItemStack::new).toList();
        *///?} else {
        return List.of(ingredient.getItems());
        //?}
    }

    //? if forge {
    private static DataResult<Ingredient> read(JsonElement json) {
        try {
            return DataResult.success(Ingredient.fromJson(json, false));
        } catch (RuntimeException exception) {
            return DataResult.error(exception::getMessage);
        }
    }
    //?}
}
