package com.shinoow.abyssalcraft.core.recipe;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.recipe.AnvilForgingRecipeSerializer;
import com.shinoow.abyssalcraft.platform.recipe.MaterializationRecipeSerializer;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.recipe.RendingRecipeSerializer;
import com.shinoow.abyssalcraft.platform.recipe.UpgradeRecipes;

/** The recipe types of the mod. */
public final class ModRecipes {

    private ModRecipes() {}

    /** {@code minecraft:recipe_type} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<RecipeType<?>> RECIPE_TYPES =
        ModRegistrar.of(Registries.RECIPE_TYPE, ModInfo.MOD_ID);

    /** {@code minecraft:recipe_serializer} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<RecipeSerializer<?>> RECIPE_SERIALIZERS =
        ModRegistrar.of(Registries.RECIPE_SERIALIZER, ModInfo.MOD_ID);

    public static final MachineRecipe.Kind CRYSTALLIZATION = new MachineRecipe.Kind("crystallization");
    public static final MachineRecipe.Kind TRANSMUTATION = new MachineRecipe.Kind("transmutation");
    public static final MachineRecipe.Kind ENGRAVING = new MachineRecipe.Kind("engraving");

    public static final Supplier<RecipeType<MaterializationRecipe>> MATERIALIZATION = RECIPE_TYPES.register("materialization", () ->
        RecipeType.<MaterializationRecipe>simple(ACRef.id("materialization")));

    public static final Supplier<RecipeSerializer<MaterializationRecipe>> MATERIALIZATION_SERIALIZER = RECIPE_SERIALIZERS.register("materialization",
        MaterializationRecipeSerializer::new);

    /** Crafting recipes whose result keeps the data of the ingredient that it is made of. */
    public static final Supplier<RecipeSerializer<UpgradeRecipes.Shaped>> SHAPED_UPGRADE =
        RECIPE_SERIALIZERS.register("shaped_upgrade", UpgradeRecipes::shaped);
    public static final Supplier<RecipeSerializer<UpgradeRecipes.Shapeless>> SHAPELESS_UPGRADE =
        RECIPE_SERIALIZERS.register("shapeless_upgrade", UpgradeRecipes::shapeless);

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
