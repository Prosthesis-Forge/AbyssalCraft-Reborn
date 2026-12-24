package com.shinoow.abyssalcraft.platform.recipe;

import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.function.BiFunction;
import java.util.function.Function;

//? if forge {
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
//?} else {
/*import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingInput;
*///?}

/**
 * Crafting recipes that make something better of one ingredient: the result keeps the enchantments, the name and all other
 * data of that ingredient, but not its wear. In a file they are written like the recipes of the game, with the ingredient
 * once more under {@code upgraded}.
 */
public final class UpgradeRecipes {

    private UpgradeRecipes() {}

    public static RecipeSerializer<Shaped> shaped() {
        return new Serializer<>(RecipeSerializer.SHAPED_RECIPE, Shaped::new, recipe -> recipe.upgraded);
    }

    public static RecipeSerializer<Shapeless> shapeless() {
        return new Serializer<>(RecipeSerializer.SHAPELESS_RECIPE, Shapeless::new, recipe -> recipe.upgraded);
    }

    public static final class Shaped extends ShapedRecipe {

        private final Ingredient upgraded;

        private Shaped(ShapedRecipe recipe, Ingredient upgraded) {
            //? if forge {
            super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(),
                recipe.getIngredients(), recipe.getResultItem(null), recipe.showNotification());
            //?} else {
            /*super(recipe.getGroup(), recipe.category(), recipe.pattern, recipe.getResultItem(null), recipe.showNotification());
            *///?}
            this.upgraded = upgraded;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return ModRecipes.SHAPED_UPGRADE.get();
        }

        //? if forge {
        @Override
        public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) {
            return upgrade(upgraded, grid, super.assemble(grid, registries));
        }
        //?} else {
        /*@Override
        public ItemStack assemble(CraftingInput grid, HolderLookup.Provider registries) {
            return upgrade(upgraded, grid, super.assemble(grid, registries));
        }
        *///?}
    }

    public static final class Shapeless extends ShapelessRecipe {

        private final Ingredient upgraded;

        private Shapeless(ShapelessRecipe recipe, Ingredient upgraded) {
            //? if forge {
            super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
            //?} else {
            /*super(recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
            *///?}
            this.upgraded = upgraded;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return ModRecipes.SHAPELESS_UPGRADE.get();
        }

        //? if forge {
        @Override
        public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) {
            return upgrade(upgraded, grid, super.assemble(grid, registries));
        }
        //?} else {
        /*@Override
        public ItemStack assemble(CraftingInput grid, HolderLookup.Provider registries) {
            return upgrade(upgraded, grid, super.assemble(grid, registries));
        }
        *///?}
    }

    private static ItemStack upgrade(Ingredient upgraded,
                                     //? if forge {
                                     CraftingContainer grid,
                                     //?} else {
                                     /*CraftingInput grid,
                                     *///?}
                                     ItemStack result) {
        //? if forge {
        int slots = grid.getContainerSize();
        //?} else {
        /*int slots = grid.size();
        *///?}
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = grid.getItem(slot);
            if (upgraded.test(stack)) {
                ItemDataCompat.upgrade(stack, result);
                break;
            }
        }
        return result;
    }

    /** Reads a recipe of the game and the ingredient that it upgrades. */
    private static final class Serializer<B extends CraftingRecipe, R extends B> implements RecipeSerializer<R> {

        //? if forge {
        private final RecipeSerializer<B> base;
        private final BiFunction<B, Ingredient, R> recipe;
        private final Function<R, Ingredient> upgraded;
        //?} else {
        /*private final MapCodec<R> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, R> streamCodec;
        *///?}

        Serializer(RecipeSerializer<B> base, BiFunction<B, Ingredient, R> recipe, Function<R, Ingredient> upgraded) {
            //? if forge {
            this.base = base;
            this.recipe = recipe;
            this.upgraded = upgraded;
            //?} else {
            /*this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                base.codec().<R>forGetter(upgrade -> upgrade),
                Ingredient.CODEC_NONEMPTY.fieldOf("upgraded").forGetter(upgraded)
            ).apply(instance, recipe));
            this.streamCodec = StreamCodec.composite(
                base.streamCodec(), upgrade -> upgrade,
                Ingredient.CONTENTS_STREAM_CODEC, upgraded,
                recipe);
            *///?}
        }

        //? if forge {
        @Override
        public R fromJson(ResourceLocation id, JsonObject json) {
            return recipe.apply(base.fromJson(id, json), Ingredient.fromJson(json.get("upgraded")));
        }

        @Override
        public R fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return recipe.apply(base.fromNetwork(id, buffer), Ingredient.fromNetwork(buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, R upgrade) {
            base.toNetwork(buffer, upgrade);
            upgraded.apply(upgrade).toNetwork(buffer);
        }
        //?} else {
        /*@Override
        public MapCodec<R> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, R> streamCodec() {
            return streamCodec;
        }
        *///?}
    }
}
