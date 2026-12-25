package com.shinoow.abyssalcraft.core.recipe;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipe;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import com.shinoow.abyssalcraft.platform.recipe.UpgradeRecipes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.function.Function;
import java.util.function.Supplier;

/** The kinds of recipes of the mod. */
public final class ModRecipes {

    private ModRecipes() {}

    public static final ModRegistrar<RecipeType<?>> RECIPE_TYPES = ModRegistrar.of(Registries.RECIPE_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<RecipeSerializer<?>> RECIPE_SERIALIZERS = ModRegistrar.of(Registries.RECIPE_SERIALIZER, ModInfo.MOD_ID);

    public static final RecipeKind<MachineRecipe> CRYSTALLIZATION = kind("crystallization", MachineRecipe::codec);
    public static final RecipeKind<MachineRecipe> TRANSMUTATION = kind("transmutation", MachineRecipe::codec);
    public static final RecipeKind<MachineRecipe> ENGRAVING = kind("engraving", MachineRecipe::codec);
    public static final RecipeKind<MaterializationRecipe> MATERIALIZATION = kind("materialization", kind -> MaterializationRecipe.CODEC);
    public static final RecipeKind<AnvilForgingRecipe> ANVIL_FORGING = kind("anvil_forging", kind -> AnvilForgingRecipe.CODEC);
    public static final RecipeKind<RendingRecipe> RENDING = kind("rending", kind -> RendingRecipe.CODEC);

    /** Crafting recipes whose result keeps the data of the ingredient that it is made of. */
    public static final Supplier<RecipeSerializer<ShapedRecipe>> SHAPED_UPGRADE =
        RECIPE_SERIALIZERS.register("shaped_upgrade", UpgradeRecipes::shaped);
    public static final Supplier<RecipeSerializer<ShapelessRecipe>> SHAPELESS_UPGRADE =
        RECIPE_SERIALIZERS.register("shapeless_upgrade", UpgradeRecipes::shapeless);

    private static <R extends DataRecipe> RecipeKind<R> kind(String name, Function<RecipeKind<R>, MapCodec<R>> codec) {
        return new RecipeKind<>(RECIPE_TYPES, RECIPE_SERIALIZERS, name, codec);
    }
}
