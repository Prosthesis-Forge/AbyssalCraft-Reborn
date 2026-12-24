package com.shinoow.abyssalcraft.core.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.shinoow.abyssalcraft.platform.recipe.RecipeCompat;

/** One input, one result and a time. */
public class ProcessingRecipe extends RecipeCompat {

    private final RecipeType<?> type;
    private final RecipeSerializer<?> serializer;

    public ProcessingRecipe(Ingredient input, ItemStack result, int time, RecipeType<?> type, RecipeSerializer<?> serializer) {
        super(input, result, time);
        this.type = type;
        this.serializer = serializer;
    }

    @Override
    public RecipeType<?> getType() {
        return type;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return serializer;
    }
}
