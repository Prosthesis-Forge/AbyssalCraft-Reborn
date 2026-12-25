package com.shinoow.abyssalcraft.platform.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

//? if >=26.1 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
*///?} else {
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
//?}

/**
 * A crafting recipe as a picture.
 *
 * @param cells  what fits into each of the nine places, row by row
 * @param shaped whether the places matter
 */
public record CraftingGrid(List<List<ItemStack>> cells, ItemStack result, boolean shaped) {

    private static final int SIZE = 3;

    /** The recipe with the id, if the player's side knows it and it is made on a crafting table. */
    public static Optional<CraftingGrid> of(Level level, ResourceLocation id) {
        //? if >=26.1 {
        /*RecipeHolder<?> holder = RecipeKind.recipes(level).byKey(ResourceKey.create(Registries.RECIPE, id));
        if (holder == null) return Optional.empty();
        ContextMap context = SlotDisplayContext.fromLevel(level);
        for (RecipeDisplay display : holder.value().display()) {
            if (display instanceof ShapedCraftingRecipeDisplay shaped) {
                return Optional.of(new CraftingGrid(cells(resolve(shaped.ingredients(), context), shaped.width()),
                    shaped.result().resolveForFirstStack(context), true));
            }
            if (display instanceof ShapelessCraftingRecipeDisplay shapeless) {
                return Optional.of(new CraftingGrid(cells(resolve(shapeless.ingredients(), context), SIZE),
                    shapeless.result().resolveForFirstStack(context), false));
            }
        }
        return Optional.empty();
        *///?} else {
        return level.getRecipeManager().byKey(id).map(held -> {
            Recipe<?> recipe = held/*? if >=1.21 {*//*.value()*//*?}*/;
            List<List<ItemStack>> parts = new ArrayList<>();
            for (Ingredient part : recipe.getIngredients()) parts.add(List.of(part.getItems()));
            boolean shaped = recipe instanceof ShapedRecipe;
            return new CraftingGrid(cells(parts, shaped ? ((ShapedRecipe) recipe).getWidth() : SIZE),
                recipe.getResultItem(level.registryAccess()), shaped);
        });
        //?}
    }

    //? if >=26.1 {
    /*private static List<List<ItemStack>> resolve(List<SlotDisplay> parts, ContextMap context) {
        return parts.stream().map(part -> part.resolveForStacks(context)).toList();
    }
    *///?}

    private static List<List<ItemStack>> cells(List<List<ItemStack>> parts, int width) {
        List<List<ItemStack>> cells = new ArrayList<>(Collections.nCopies(SIZE * SIZE, List.of()));
        for (int index = 0; index < parts.size(); index++) cells.set(index / width * SIZE + index % width, parts.get(index));
        return cells;
    }
}
