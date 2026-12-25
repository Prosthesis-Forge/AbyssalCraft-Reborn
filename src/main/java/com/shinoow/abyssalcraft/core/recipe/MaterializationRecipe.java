package com.shinoow.abyssalcraft.core.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipe;
import com.shinoow.abyssalcraft.platform.recipe.RecipeResult;
import net.minecraft.util.ExtraCodecs;

import java.util.List;

/** What a materializer makes of up to five sorts of crystals from a bag. */
public final class MaterializationRecipe extends DataRecipe {

    private static final int MAX_INPUTS = 5;

    static final MapCodec<MaterializationRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ExtraCodecs.nonEmptyList(CountedIngredient.CODEC.listOf()).fieldOf("inputs").forGetter(MaterializationRecipe::inputs),
        RecipeResult.CODEC.fieldOf("result").forGetter(MaterializationRecipe::made)
    ).apply(instance, MaterializationRecipe::new));

    private final List<CountedIngredient> inputs;

    public MaterializationRecipe(List<CountedIngredient> inputs, RecipeResult result) {
        super(ModRecipes.MATERIALIZATION, result);
        if (inputs.size() > MAX_INPUTS) {
            throw new IllegalArgumentException("A materializer takes at most " + MAX_INPUTS + " sorts of crystals");
        }
        this.inputs = List.copyOf(inputs);
    }

    public List<CountedIngredient> inputs() {
        return inputs;
    }
}
