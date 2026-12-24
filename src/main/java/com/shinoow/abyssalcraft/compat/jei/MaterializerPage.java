package com.shinoow.abyssalcraft.compat.jei;

import java.util.Arrays;
import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.machine.materializer.Materializers;
import com.shinoow.abyssalcraft.core.recipe.CountedIngredient;
import com.shinoow.abyssalcraft.core.recipe.MaterializationRecipe;
import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/** What the materializer makes out of crystals. */
final class MaterializerPage extends Page<MaterializationRecipe> {

    static final RecipeType<MaterializationRecipe> TYPE = type("materialization", MaterializationRecipe.class);
    private static final int[] INPUTS = {3, 26, 50, 73, 96};


    MaterializerPage(IGuiHelper gui) {
        super(TYPE, Component.translatable("container.abyssalcraft.materializer"),
            gui.createDrawableItemLike(Materializers.MATERIALIZER.get()), 116, 72,
            gui.createDrawable(ACRef.id("textures/gui/container/materializer_nei.png"), 32, 47, 116, 72));
    }

    @Override
    List<MaterializationRecipe> recipes(Level level) {
        return DataRecipeCompat.allOfType(level, ModRecipes.MATERIALIZATION.get());
    }

    @Override
    List<ItemStack> makers() {
        return List.of(new ItemStack(Materializers.MATERIALIZER.get()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MaterializationRecipe recipe, IFocusGroup focuses) {
        for (int index = 0; index < recipe.inputs().size(); index++) {
            CountedIngredient input = recipe.inputs().get(index);
            builder.addInputSlot(INPUTS[index], 3).addItemStacks(Arrays.stream(input.ingredient().getItems())
                .map(stack -> stack.copyWithCount(input.count())).toList());
        }
        builder.addOutputSlot(50, 55).addItemStack(recipe.result());
    }
}
