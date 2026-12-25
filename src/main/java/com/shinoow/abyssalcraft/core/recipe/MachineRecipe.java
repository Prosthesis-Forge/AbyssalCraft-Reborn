package com.shinoow.abyssalcraft.core.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipe;
import com.shinoow.abyssalcraft.platform.recipe.IngredientCompat;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import com.shinoow.abyssalcraft.platform.recipe.RecipeResult;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

/** What a machine makes of one item, with a tool if the recipe asks for one. {@code experience} counts per item made. */
public final class MachineRecipe extends DataRecipe {

    public static final int USUAL_TIME = 200;

    private final Ingredient input;
    private final Optional<Ingredient> tool;
    private final Optional<RecipeResult> secondaryResult;
    private final float experience;
    private final int time;

    private MachineRecipe(RecipeKind<MachineRecipe> kind, Ingredient input, Optional<Ingredient> tool, RecipeResult result,
                          Optional<RecipeResult> secondaryResult, float experience, int time) {
        super(kind, result);
        this.input = input;
        this.tool = tool;
        this.secondaryResult = secondaryResult;
        this.experience = experience;
        this.time = time;
    }

    static MapCodec<MachineRecipe> codec(RecipeKind<MachineRecipe> kind) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
            IngredientCompat.CODEC.fieldOf("input").forGetter(MachineRecipe::input),
            IngredientCompat.CODEC.optionalFieldOf("tool").forGetter(MachineRecipe::tool),
            RecipeResult.CODEC.fieldOf("result").forGetter(MachineRecipe::made),
            RecipeResult.CODEC.optionalFieldOf("secondary_result").forGetter(recipe -> recipe.secondaryResult),
            Codec.floatRange(0.0F, Float.MAX_VALUE).optionalFieldOf("experience", 0.0F).forGetter(MachineRecipe::experience),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("time", USUAL_TIME).forGetter(MachineRecipe::time)
        ).apply(instance, (input, tool, result, secondaryResult, experience, time) ->
            new MachineRecipe(kind, input, tool, result, secondaryResult, experience, time)));
    }

    public Ingredient input() {
        return input;
    }

    public Optional<Ingredient> tool() {
        return tool;
    }

    /** What the machine makes besides the result, or an empty stack. */
    public ItemStack secondaryResult() {
        return secondaryResult.map(RecipeResult::stack).orElse(ItemStack.EMPTY);
    }

    public float experience() {
        return experience;
    }

    public int time() {
        return time;
    }

    public boolean matches(ItemStack stack, ItemStack helper) {
        return input.test(stack) && (tool.isEmpty() || tool.get().test(helper));
    }
}
