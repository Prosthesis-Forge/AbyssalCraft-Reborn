package com.shinoow.abyssalcraft.core.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Optional;

import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/** Forges two items into one on an anvil, at a price in levels. */
public class AnvilForgingRecipe extends DataRecipeCompat {

    private final Ingredient input1;
    private final Ingredient input2;
    private final int price;
    private final String forgingType;

    public AnvilForgingRecipe(Ingredient input1, Ingredient input2, ItemStack result, int price, String forgingType) {
        super(result);
        this.input1 = input1;
        this.input2 = input2;
        this.price = price;
        this.forgingType = forgingType;
    }

    public Ingredient input1() { return input1; }
    public Ingredient input2() { return input2; }
    public int price() { return price; }
    public String forgingType() { return forgingType; }

    public boolean matches(ItemStack left, ItemStack right) {
        return input1.test(left) && input2.test(right);
    }

    /**
     * What the anvil makes of a whole stack, each with one item from the right. It keeps the data of the left item. Empty
     * if there is too little on the right, or if the result would not fit into one stack.
     */
    public ItemStack forge(ItemStack left, ItemStack right) {
        int count = left.getCount() * result.getCount();
        if (right.getCount() < left.getCount() || count > result.getMaxStackSize()) return ItemStack.EMPTY;
        ItemStack forged = result.copy();
        ItemDataCompat.upgrade(left, forged);
        forged.setCount(count);
        return forged;
    }

    public static Optional<AnvilForgingRecipe> find(Level level, ItemStack left, ItemStack right) {
        return DataRecipeCompat.findEntry(level, ModRecipes.ANVIL_FORGING.get(),
            recipe -> recipe.matches(left, right)).map(DataRecipeCompat.Entry::value);
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ANVIL_FORGING.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ANVIL_FORGING_SERIALIZER.get();
    }
}
