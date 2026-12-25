package com.shinoow.abyssalcraft.platform.recipe;

import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.List;

//? if forge {
import com.google.gson.JsonObject;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
//?} else {
/*import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.crafting.CraftingInput;
*///?}

//? if >=26.1 {
/*import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
*///?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}

/**
 * Crafting recipes that make something better of one ingredient: the result keeps the enchantments, the name and all other
 * data of that ingredient, but not its wear. In a file they are written like the recipes of the game, with the ingredient
 * once more under {@code upgraded}.
 */
public final class UpgradeRecipes {

    private UpgradeRecipes() {}

    //? if >=26.1 {
    /*// The recipes of the game keep their result and the ingredients to themselves, so those are read once more.
    public static RecipeSerializer<ShapedRecipe> shaped() {
        return RecipeKind.serializer(RecordCodecBuilder.<ShapedRecipe>mapCodec(instance -> instance.group(
            ShapedRecipe.MAP_CODEC.forGetter(recipe -> recipe),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> ((Shaped) recipe).made),
            IngredientCompat.CODEC.fieldOf("upgraded").forGetter(recipe -> ((Shaped) recipe).upgraded)
        ).apply(instance, Shaped::new)));
    }

    public static RecipeSerializer<ShapelessRecipe> shapeless() {
        return RecipeKind.serializer(RecordCodecBuilder.<ShapelessRecipe>mapCodec(instance -> instance.group(
            ShapelessRecipe.MAP_CODEC.forGetter(recipe -> recipe),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> ((Shapeless) recipe).made),
            IngredientCompat.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(recipe -> ((Shapeless) recipe).parts),
            IngredientCompat.CODEC.fieldOf("upgraded").forGetter(recipe -> ((Shapeless) recipe).upgraded)
        ).apply(instance, Shapeless::new)));
    }
    *///?} else if >=1.21 {
    /*public static RecipeSerializer<ShapedRecipe> shaped() {
        return RecipeKind.serializer(RecordCodecBuilder.<ShapedRecipe>mapCodec(instance -> instance.group(
            RecipeSerializer.SHAPED_RECIPE.codec().forGetter(recipe -> recipe),
            IngredientCompat.CODEC.fieldOf("upgraded").forGetter(recipe -> ((Shaped) recipe).upgraded)
        ).apply(instance, Shaped::new)));
    }

    public static RecipeSerializer<ShapelessRecipe> shapeless() {
        return RecipeKind.serializer(RecordCodecBuilder.<ShapelessRecipe>mapCodec(instance -> instance.group(
            RecipeSerializer.SHAPELESS_RECIPE.codec().forGetter(recipe -> recipe),
            IngredientCompat.CODEC.fieldOf("upgraded").forGetter(recipe -> ((Shapeless) recipe).upgraded)
        ).apply(instance, Shapeless::new)));
    }
    *///?} else {
    public static RecipeSerializer<ShapedRecipe> shaped() {
        return serializer(RecipeSerializer.SHAPED_RECIPE, Shaped::new, recipe -> ((Shaped) recipe).upgraded);
    }

    public static RecipeSerializer<ShapelessRecipe> shapeless() {
        return serializer(RecipeSerializer.SHAPELESS_RECIPE, Shapeless::new, recipe -> ((Shapeless) recipe).upgraded);
    }

    private static <B extends CraftingRecipe> RecipeSerializer<B> serializer(
            RecipeSerializer<B> base, BiFunction<B, Ingredient, B> recipe, Function<B, Ingredient> upgraded) {
        return new RecipeSerializer<>() {
            @Override
            public B fromJson(ResourceLocation id, JsonObject json) {
                return recipe.apply(base.fromJson(id, json), Ingredient.fromJson(json.get("upgraded")));
            }

            @Override
            public B fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
                return recipe.apply(base.fromNetwork(id, buffer), Ingredient.fromNetwork(buffer));
            }

            @Override
            public void toNetwork(FriendlyByteBuf buffer, B upgrade) {
                base.toNetwork(buffer, upgrade);
                upgraded.apply(upgrade).toNetwork(buffer);
            }
        };
    }
    //?}

    private static final class Shaped extends ShapedRecipe {

        private final Ingredient upgraded;

        //? if >=26.1 {
        /*private final ItemStackTemplate made;

        private Shaped(ShapedRecipe recipe, ItemStackTemplate made, Ingredient upgraded) {
            super(new Recipe.CommonInfo(recipe.showNotification()),
                new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group()), recipe.pattern, made);
            this.made = made;
            this.upgraded = upgraded;
        }
        *///?} else {
        private Shaped(ShapedRecipe recipe, Ingredient upgraded) {
            //? if forge {
            super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(),
                recipe.getIngredients(), recipe.getResultItem(null), recipe.showNotification());
            //?} else {
            /*super(recipe.getGroup(), recipe.category(), recipe.pattern, recipe.getResultItem(null), recipe.showNotification());
            *///?}
            this.upgraded = upgraded;
        }
        //?}

        @Override
        public RecipeSerializer<ShapedRecipe> getSerializer() {
            return ModRecipes.SHAPED_UPGRADE.get();
        }

        //? if >=26.1 {
        /*@Override
        public ItemStack assemble(CraftingInput grid) {
            return upgrade(upgraded, grid.items(), super.assemble(grid));
        }
        *///?} else if >=1.21 {
        /*@Override
        public ItemStack assemble(CraftingInput grid, HolderLookup.Provider registries) {
            return upgrade(upgraded, grid.items(), super.assemble(grid, registries));
        }
        *///?} else {
        @Override
        public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) {
            return upgrade(upgraded, grid.getItems(), super.assemble(grid, registries));
        }
        //?}
    }

    private static final class Shapeless extends ShapelessRecipe {

        private final Ingredient upgraded;

        //? if >=26.1 {
        /*private final ItemStackTemplate made;
        private final List<Ingredient> parts;

        private Shapeless(ShapelessRecipe recipe, ItemStackTemplate made, List<Ingredient> parts, Ingredient upgraded) {
            super(new Recipe.CommonInfo(recipe.showNotification()),
                new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group()), made, parts);
            this.made = made;
            this.parts = parts;
            this.upgraded = upgraded;
        }
        *///?} else {
        private Shapeless(ShapelessRecipe recipe, Ingredient upgraded) {
            //? if forge {
            super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
            //?} else {
            /*super(recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
            *///?}
            this.upgraded = upgraded;
        }
        //?}

        @Override
        public RecipeSerializer<ShapelessRecipe> getSerializer() {
            return ModRecipes.SHAPELESS_UPGRADE.get();
        }

        //? if >=26.1 {
        /*@Override
        public ItemStack assemble(CraftingInput grid) {
            return upgrade(upgraded, grid.items(), super.assemble(grid));
        }
        *///?} else if >=1.21 {
        /*@Override
        public ItemStack assemble(CraftingInput grid, HolderLookup.Provider registries) {
            return upgrade(upgraded, grid.items(), super.assemble(grid, registries));
        }
        *///?} else {
        @Override
        public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) {
            return upgrade(upgraded, grid.getItems(), super.assemble(grid, registries));
        }
        //?}
    }

    private static ItemStack upgrade(Ingredient upgraded, List<ItemStack> grid, ItemStack result) {
        grid.stream().filter(upgraded).findFirst().ifPresent(stack -> ItemDataCompat.upgrade(stack, result));
        return result;
    }
}
