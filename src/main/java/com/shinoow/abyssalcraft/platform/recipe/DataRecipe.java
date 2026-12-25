package com.shinoow.abyssalcraft.platform.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

//? if forge {
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
//?} else {
/*import net.minecraft.world.item.crafting.RecipeInput;
*///?}

//? if >=26.1 {
/*import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
*///?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}

/** A recipe that no crafting grid matches, but the code that uses it. */
public abstract class DataRecipe implements Recipe</*? if forge {*/Container/*?} else {*//*RecipeInput*//*?}*/> {

    private final RecipeKind<?> kind;
    private final RecipeResult result;
    //? if forge {
    /** Set by the kind when it reads the recipe. */
    ResourceLocation id;
    //?}

    protected DataRecipe(RecipeKind<?> kind, RecipeResult result) {
        this.kind = kind;
        this.result = result;
    }

    /** What the recipe makes, for looking only. */
    public final ItemStack result() {
        return result.stack();
    }

    /** What the recipe makes, as the file says it. */
    public final RecipeResult made() {
        return result;
    }

    /** The recipe book does not show it. */
    @Override
    public final boolean isSpecial() {
        return true;
    }

    //? if >=26.1 {
    /*@Override
    public final RecipeType<? extends DataRecipe> getType() {
        return kind.type();
    }

    @Override
    public final RecipeSerializer<? extends DataRecipe> getSerializer() {
        return kind.serializer();
    }

    @Override
    public final boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public final ItemStack assemble(RecipeInput input) {
        return result().copy();
    }

    @Override
    public final boolean showNotification() {
        return false;
    }

    @Override
    public final String group() {
        return "";
    }

    @Override
    public final PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public final RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
    *///?} else {
    @Override
    public final RecipeType<?> getType() {
        return kind.type();
    }

    @Override
    public final RecipeSerializer<?> getSerializer() {
        return kind.serializer();
    }

    @Override
    public final boolean canCraftInDimensions(int width, int height) {
        return true;
    }
    //?}

    //? if >=1.21 && <26.1 {
    /*@Override
    public final boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public final ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return result().copy();
    }

    @Override
    public final ItemStack getResultItem(HolderLookup.Provider registries) {
        return result();
    }
    *///?}

    //? if forge {
    @Override
    public final ResourceLocation getId() {
        return id;
    }

    @Override
    public final boolean matches(Container input, Level level) {
        return false;
    }

    @Override
    public final ItemStack assemble(Container input, RegistryAccess registries) {
        return result().copy();
    }

    @Override
    public final ItemStack getResultItem(RegistryAccess registries) {
        return result();
    }
    //?}
}
