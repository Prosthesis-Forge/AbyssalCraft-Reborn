package com.shinoow.abyssalcraft.core.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipe;
import com.shinoow.abyssalcraft.platform.recipe.IngredientCompat;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import com.shinoow.abyssalcraft.platform.recipe.RecipeResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.Optional;

/** Forges two items into one on an anvil, at a price in levels. */
public final class AnvilForgingRecipe extends DataRecipe {

    static final MapCodec<AnvilForgingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        IngredientCompat.CODEC.fieldOf("input1").forGetter(AnvilForgingRecipe::input1),
        IngredientCompat.CODEC.fieldOf("input2").forGetter(AnvilForgingRecipe::input2),
        RecipeResult.CODEC.fieldOf("result").forGetter(AnvilForgingRecipe::made),
        Codec.INT.optionalFieldOf("price", 1).forGetter(AnvilForgingRecipe::price),
        Codec.STRING.optionalFieldOf("forging_type", "default").forGetter(AnvilForgingRecipe::forgingType)
    ).apply(instance, AnvilForgingRecipe::new));

    private final Ingredient input1;
    private final Ingredient input2;
    private final int price;
    private final String forgingType;

    private AnvilForgingRecipe(Ingredient input1, Ingredient input2, RecipeResult result, int price, String forgingType) {
        super(ModRecipes.ANVIL_FORGING, result);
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
        int count = left.getCount() * result().getCount();
        if (right.getCount() < left.getCount() || count > result().getMaxStackSize()) return ItemStack.EMPTY;
        ItemStack forged = result().copy();
        ItemDataCompat.upgrade(left, forged);
        forged.setCount(count);
        return forged;
    }

    public static Optional<AnvilForgingRecipe> find(Level level, ItemStack left, ItemStack right) {
        return ModRecipes.ANVIL_FORGING.find(level, recipe -> recipe.matches(left, right)).map(RecipeKind.Entry::recipe);
    }
}
