package com.shinoow.abyssalcraft.platform.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

//? if forge {
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
//?} else {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeInput;
*///?}

/** A recipe that is not matched by a crafting grid but read by the code that uses it. */
public abstract class DataRecipeCompat implements Recipe<
        //? if forge {
        Container
        //?} else {
        /*RecipeInput
        *///?}
        > {

    protected final ItemStack result;

    //? if forge {
    private ResourceLocation id;
    //?}

    protected DataRecipeCompat(ItemStack result) {
        this.result = result;
    }

    public ItemStack result() { return result; }

    public record Entry<T extends DataRecipeCompat>(ResourceLocation id, T value) {}

    /** Changes when the recipes are loaded again, so whoever remembers a recipe can tell that it is out of date. */
    public static Object source(Level level) {
        return level.getRecipeManager();
    }

    /** All recipes of the type, with their ids. */
    public static <T extends DataRecipeCompat> List<Entry<T>> entriesOfType(Level level, RecipeType<T> type) {
        //? if forge {
        return level.getRecipeManager().getAllRecipesFor(type).stream()
            .map(recipe -> new Entry<>(recipe.getId(), recipe)).toList();
        //?} else {
        /*return level.getRecipeManager().getAllRecipesFor(type).stream()
            .map(holder -> new Entry<>(holder.id(), holder.value())).toList();
        *///?}
    }

    public static <T extends DataRecipeCompat> List<T> allOfType(Level level, RecipeType<T> type) {
        return entriesOfType(level, type).stream().map(Entry::value).toList();
    }

    /** The first recipe of the type that passes the test. */
    public static <T extends DataRecipeCompat> Optional<Entry<T>> findEntry(
            Level level, RecipeType<T> type, Predicate<T> test) {
        return entriesOfType(level, type).stream().filter(entry -> test.test(entry.value())).findFirst();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    //? if forge {
    /** 1.20.1 only: the serializer assigns the id parsed from the recipe file path. */
    public void assignId(ResourceLocation recipeId) {
        this.id = recipeId;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public boolean matches(Container inv, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(Container inv, RegistryAccess registries) {
        return result.copy();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return result;
    }
    //?} else {
    /*@Override
    public boolean matches(RecipeInput inv, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput inv, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }
    *///?}

    @Override
    public abstract RecipeType<?> getType();

    @Override
    public abstract RecipeSerializer<?> getSerializer();
}
