package com.shinoow.abyssalcraft.compat.jei;

import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe;
import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/** What an anvil makes out of two items, and for how many levels. */
final class AnvilPage extends Page<AnvilForgingRecipe> {

    AnvilPage(IGuiHelper gui) {
        super(type("anvil_forging", AnvilForgingRecipe.class), Component.translatable("jei.abyssalcraft.anvil_forging"),
            gui.createDrawableItemLike(Items.ANVIL), 125, 38, null);
    }

    @Override
    List<AnvilForgingRecipe> recipes(Level level) {
        return DataRecipeCompat.allOfType(level, ModRecipes.ANVIL_FORGING.get());
    }

    @Override
    List<ItemStack> makers() {
        return List.of(new ItemStack(Items.ANVIL), new ItemStack(Items.CHIPPED_ANVIL), new ItemStack(Items.DAMAGED_ANVIL));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, AnvilForgingRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(1, 1).setStandardSlotBackground().addIngredients(recipe.input1());
        builder.addInputSlot(50, 1).setStandardSlotBackground().addIngredients(recipe.input2());
        builder.addOutputSlot(108, 1).setStandardSlotBackground().addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, AnvilForgingRecipe recipe, IFocusGroup focuses) {
        builder.addRecipePlusSign().setPosition(27, 3);
        builder.addRecipeArrow().setPosition(76, 1);
        addLines(builder, 1, 26, List.of(Component.translatable("jei.abyssalcraft.anvil_price", recipe.price())));
    }
}
