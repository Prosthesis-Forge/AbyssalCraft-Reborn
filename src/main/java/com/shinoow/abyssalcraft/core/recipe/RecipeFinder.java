package com.shinoow.abyssalcraft.core.recipe;

import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Finds the recipe for what lies in a machine, and searches again only when that changes or the recipes are reloaded. */
public final class RecipeFinder {

    private final RecipeKind<MachineRecipe> kind;
    private Object recipes;
    private ItemStack input = ItemStack.EMPTY;
    private ItemStack helper = ItemStack.EMPTY;
    private RecipeKind.Entry<MachineRecipe> found;

    public RecipeFinder(RecipeKind<MachineRecipe> kind) {
        this.kind = kind;
    }

    /** The recipe for the two stacks, or {@code null}. */
    public RecipeKind.Entry<MachineRecipe> find(Level level, ItemStack input, ItemStack helper) {
        if (input.isEmpty()) return null;
        Object current = RecipeKind.source(level);
        if (current != recipes || !ItemDataCompat.isSame(input, this.input) || !ItemDataCompat.isSame(helper, this.helper)) {
            recipes = current;
            this.input = input.copy();
            this.helper = helper.copy();
            found = kind.find(level, recipe -> recipe.matches(input, helper)).orElse(null);
        }
        return found;
    }

    /** Whether any recipe of the kind takes {@code stack}, whatever the tool. */
    public static boolean accepts(Level level, RecipeKind<MachineRecipe> kind, ItemStack stack) {
        return kind.find(level, recipe -> recipe.input().test(stack)).isPresent();
    }
}
