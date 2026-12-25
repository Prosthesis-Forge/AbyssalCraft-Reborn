package com.shinoow.abyssalcraft.core.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.platform.recipe.IngredientCompat;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;

/** So many of one ingredient. */
public record CountedIngredient(Ingredient ingredient, int count) {

    static final Codec<CountedIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        IngredientCompat.CODEC.fieldOf("ingredient").forGetter(CountedIngredient::ingredient),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(CountedIngredient::count)
    ).apply(instance, CountedIngredient::new));
}
