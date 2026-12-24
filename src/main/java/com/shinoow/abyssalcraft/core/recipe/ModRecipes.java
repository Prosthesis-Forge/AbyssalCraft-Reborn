package com.shinoow.abyssalcraft.core.recipe;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.recipe.AnvilForgingRecipeSerializer;
import com.shinoow.abyssalcraft.platform.recipe.CrystallizationRecipeSerializer;
import com.shinoow.abyssalcraft.platform.recipe.MaterializationRecipeSerializer;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.recipe.RendingRecipeSerializer;
import com.shinoow.abyssalcraft.platform.recipe.TransmutationRecipeSerializer;

/** The recipe types of the mod. */
public final class ModRecipes {

    private ModRecipes() {}

    /** {@code minecraft:recipe_type} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<RecipeType<?>> RECIPE_TYPES =
        ModRegistrar.of(Registries.RECIPE_TYPE, ModInfo.MOD_ID);

    /** {@code minecraft:recipe_serializer} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<RecipeSerializer<?>> RECIPE_SERIALIZERS =
        ModRegistrar.of(Registries.RECIPE_SERIALIZER, ModInfo.MOD_ID);

    public static final Supplier<RecipeType<CrystallizationRecipe>> CRYSTALLIZATION = RECIPE_TYPES.register("crystallization", () ->
        RecipeType.<CrystallizationRecipe>simple(ACRef.id("crystallization")));

    public static final Supplier<RecipeSerializer<CrystallizationRecipe>> CRYSTALLIZATION_SERIALIZER = RECIPE_SERIALIZERS.register("crystallization",
        CrystallizationRecipeSerializer::new);

    public static final Supplier<RecipeType<MaterializationRecipe>> MATERIALIZATION = RECIPE_TYPES.register("materialization", () ->
        RecipeType.<MaterializationRecipe>simple(ACRef.id("materialization")));

    public static final Supplier<RecipeSerializer<MaterializationRecipe>> MATERIALIZATION_SERIALIZER = RECIPE_SERIALIZERS.register("materialization",
        MaterializationRecipeSerializer::new);

    public static final Supplier<RecipeType<TransmutationRecipe>> TRANSMUTATION = RECIPE_TYPES.register("transmutation", () ->
        RecipeType.<TransmutationRecipe>simple(ACRef.id("transmutation")));

    public static final Supplier<RecipeSerializer<TransmutationRecipe>> TRANSMUTATION_SERIALIZER = RECIPE_SERIALIZERS.register("transmutation",
        TransmutationRecipeSerializer::new);

    // Anvil forging (input1 + input2 -> result, + price + forging_type)
    public static final Supplier<RecipeType<AnvilForgingRecipe>> ANVIL_FORGING = RECIPE_TYPES.register("anvil_forging", () ->
        RecipeType.<AnvilForgingRecipe>simple(ACRef.id("anvil_forging")));

    public static final Supplier<RecipeSerializer<AnvilForgingRecipe>> ANVIL_FORGING_SERIALIZER = RECIPE_SERIALIZERS.register("anvil_forging", () ->
        new AnvilForgingRecipeSerializer());

    // Rending (name + max_energy + entity -> result essence)
    public static final Supplier<RecipeType<RendingRecipe>> RENDING = RECIPE_TYPES.register("rending", () ->
        RecipeType.<RendingRecipe>simple(ACRef.id("rending")));

    public static final Supplier<RecipeSerializer<RendingRecipe>> RENDING_SERIALIZER = RECIPE_SERIALIZERS.register("rending", () ->
        new RendingRecipeSerializer());

}
