package com.shinoow.abyssalcraft.compat.jei;

import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.recipe.MachineRecipe;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/** What a machine makes, on a cutout of its screen. */
final class MachinePage extends Page<MachineRecipe> {

    /** Where the cutout begins on the screen. */
    static final int LEFT = 55;
    private static final int TOP = 16;
    private static final int HEIGHT = 54;
    private static final int FIRST_RESULT = 61;
    private static final int SLOT = 18;

    private final Machine machine;
    private final IGuiHelper gui;

    MachinePage(IGuiHelper gui, Machine machine) {
        super(type(machine), machine.title(), gui.createDrawableItemLike(machine.block()),
            width(machine), HEIGHT, gui.createDrawable(picture(machine), LEFT, TOP, width(machine), HEIGHT));
        this.machine = machine;
        this.gui = gui;
    }

    private static int width(Machine machine) {
        return FIRST_RESULT + machine.results() * SLOT + 3;
    }

    static RecipeType<MachineRecipe> type(Machine machine) {
        return type(machine.recipes().name(), MachineRecipe.class);
    }

    static ResourceLocation picture(Machine machine) {
        return ACRef.id("textures/gui/container/" + machine.id() + (machine.fuels() == null ? ".png" : "_nei.png"));
    }

    @Override
    List<MachineRecipe> recipes(Level level) {
        return DataRecipeCompat.allOfType(level, machine.recipes().type());
    }

    @Override
    List<ItemStack> makers() {
        return List.of(new ItemStack(machine.block()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MachineRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(1, 1).addIngredients(recipe.input());
        recipe.tool().ifPresent(tool -> builder.addInputSlot(1, 37).addIngredients(tool));
        builder.addOutputSlot(FIRST_RESULT, 19).addItemStack(recipe.result());
        if (!recipe.secondaryResult().isEmpty()) {
            builder.addOutputSlot(FIRST_RESULT + SLOT, 19).addItemStack(recipe.secondaryResult());
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, MachineRecipe recipe, IFocusGroup focuses) {
        builder.addDrawable(gui.drawableBuilder(picture(machine), 176, 14, 24, 16)
            .buildAnimated(recipe.time(), StartDirection.LEFT, false), 24, 18);
        if (machine.fuels() != null) {
            builder.addDrawable(gui.drawableBuilder(picture(machine), 176, 0, 14, 13)
                .buildAnimated(300, StartDirection.TOP, true), 1, 20);
        }
    }
}
