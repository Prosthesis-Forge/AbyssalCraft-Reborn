package com.shinoow.abyssalcraft.compat.jei;

import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.machine.Machine;

/** What a machine burns. */
final class FuelPage extends Page<FuelPage.Fuel> {

    record Fuel(ItemStack stack, int ticks) {}

    private static final int HEIGHT = 32;

    private final Machine machine;
    private final IGuiHelper gui;

    FuelPage(IGuiHelper gui, Machine machine) {
        super(type(machine), Component.translatable("jei.abyssalcraft." + machine.id() + "_fuel"),
            gui.createDrawable(MachinePage.picture(machine), 176, 0, 14, 13), 140, HEIGHT,
            gui.createDrawable(MachinePage.picture(machine), MachinePage.LEFT, 38, 18, HEIGHT));
        this.machine = machine;
        this.gui = gui;
    }

    static RecipeType<Fuel> type(Machine machine) {
        return type(machine.id() + "_fuel", Fuel.class);
    }

    @Override
    List<Fuel> recipes(Level level) {
        return machine.fuels().examples().stream().map(stack -> new Fuel(stack, machine.fuels().ticks(stack))).toList();
    }

    @Override
    List<ItemStack> makers() {
        return List.of(new ItemStack(machine.block()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Fuel fuel, IFocusGroup focuses) {
        builder.addInputSlot(1, 15).addItemStack(fuel.stack());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Fuel fuel, IFocusGroup focuses) {
        builder.addDrawable(gui.drawableBuilder(MachinePage.picture(machine), 176, 0, 14, 13)
            .buildAnimated(Math.min(fuel.ticks(), 600), StartDirection.TOP, true), 1, 0);
        addLines(builder, 24, 19, List.of(Component.translatable("jei.abyssalcraft.fuel_time", fuel.ticks())));
    }
}
