package com.shinoow.abyssalcraft.compat.jei;

import java.util.List;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.ModInfo;

/** One sort of recipes in JEI: how they look, which there are and what makes them. */
abstract class Page<T> extends AbstractRecipeCategory<T> {

    static final int LINE_HEIGHT = 10;
    private static final int TEXT_COLOR = 0x404040;

    private final IDrawable background;

    /** {@code background} is drawn below everything else, or is null. */
    Page(RecipeType<T> type, Component title, IDrawable icon, int width, int height, IDrawable background) {
        super(type, title, icon, width, height);
        this.background = background;
    }

    static <T> RecipeType<T> type(String id, Class<T> recipe) {
        return RecipeType.create(ModInfo.MOD_ID, id, recipe);
    }

    abstract List<T> recipes(Level level);

    /** The blocks and items that the recipes are made with. */
    abstract List<ItemStack> makers();

    final void addRecipes(IRecipeRegistration registration, Level level) {
        registration.addRecipes(getRecipeType(), recipes(level));
    }

    final void addMakers(IRecipeCatalystRegistration registration) {
        for (ItemStack maker : makers()) registration.addRecipeCatalyst(maker, getRecipeType());
    }

    /** Writes the lines below each other. */
    final void addLines(IRecipeExtrasBuilder builder, int x, int y, List<Component> lines) {
        for (Component line : lines) {
            builder.addText(line, getWidth() - x, LINE_HEIGHT).setPosition(x, y).setColor(TEXT_COLOR);
            y += LINE_HEIGHT;
        }
    }

    @Override
    public final void draw(T recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        if (background != null) background.draw(graphics);
    }
}
