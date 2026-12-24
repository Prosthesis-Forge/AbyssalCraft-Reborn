package com.shinoow.abyssalcraft.core.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/** How much energy a creature gives and which essence it becomes. */
public class RendingRecipe extends DataRecipeCompat {

    private final String energyName;
    private final int maxEnergy;
    private final String entity;
    private final int dimension;

    public RendingRecipe(String energyName, int maxEnergy, ItemStack result, String entity, int dimension) {
        super(result);
        this.energyName = energyName;
        this.maxEnergy = maxEnergy;
        this.entity = entity;
        this.dimension = dimension;
    }

    public String energyName() { return energyName; }
    public int maxEnergy() { return maxEnergy; }
    public String entity() { return entity; }
    public int dimension() { return dimension; }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.RENDING.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.RENDING_SERIALIZER.get();
    }
}
