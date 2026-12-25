package com.shinoow.abyssalcraft.platform.plague;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Level;

import java.util.List;

//? if >=26.4 {
/*import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.core.datagen.Json;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.Optional;
*///?} else if >=1.21 {
/*import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
*///?}

//? if >=1.21 {
/*import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.IEventBus;
*///?} else {
import com.shinoow.abyssalcraft.platform.LifecycleCompat;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.eventbus.api.IEventBus;
//?}

/** Adds recipes to the brewing stands, and asks what one would brew. */
public final class PotionBrewingCompat {

    private PotionBrewingCompat() {}

    /** The ids of a potion, of an item, and of the potion they become together. */
    public record Mix(String from, String ingredient, String to) {}

    /** Adds the recipes to the game. From 26.4 on they are data, which {@link #generator} writes. */
    public static void attach(IEventBus modBus, List<Mix> mixes) {
        //? if >=1.21 && <26.4 {
        /*EventBuses.game().addListener((RegisterBrewingRecipesEvent event) -> mixes.forEach(mix ->
            event.getBuilder().addMix(potion(mix.from()), item(mix.ingredient()), potion(mix.to()))));
        *///?}
        //? if <1.21 {
        LifecycleCompat.onSetup(modBus, () -> mixes.forEach(PotionBrewingCompat::add));
        //?}
    }

    /** Writes the recipes where they are data. */
    public static void write(Datagen.Sink sink, List<Mix> mixes) {
        //? if >=26.4 {
        /*for (Mix mix : mixes) {
            for (String bottle : List.of("potion", "splash_potion", "lingering_potion")) {
                String item = "minecraft:" + bottle;
                JsonObject recipe = Json.object(
                    "type", "minecraft:brewing",
                    "input", Json.object("item", item, "potion_contents", Json.object("potions", mix.from())),
                    "reagent", Json.object("item", mix.ingredient()),
                    "output", Json.object("id", item,
                        "components", Json.object("minecraft:potion_contents", Json.object("potion", mix.to()))));
                sink.json(Datagen.Kind.RECIPE, "brewing/" + bottle + "_" + path(mix.from()) + "_" + path(mix.ingredient()), recipe);
            }
        }
        *///?}
    }

    //? if >=26.4 {
    /*private static String path(String id) {
        return ACRef.parse(id).getPath();
    }
    *///?}

    //? if <1.21 {
    private static void add(Mix mix) {
        for (Item bottle : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
            BrewingRecipeRegistry.addRecipe(PartialNBTIngredient.of(bottle, bottle(bottle, mix.from()).getTag()),
                Ingredient.of(item(mix.ingredient())), bottle(bottle, mix.to()));
        }
    }
    //?}

    /** A bottle with the potion of this id. */
    public static ItemStack bottle(Item bottle, String potion) {
        //? if >=1.21 {
        /*return PotionContents.createItemStack(bottle, potion(potion));
        *///?} else {
        return PotionUtils.setPotion(new ItemStack(bottle), potion(potion).value());
        //?}
    }

    private static Holder<Potion> potion(String id) {
        return RegistryCompat.holder(BuiltInRegistries.POTION, ResourceKey.create(Registries.POTION, ACRef.parse(id)));
    }

    private static Item item(String id) {
        return RegistryCompat.holder(BuiltInRegistries.ITEM, ResourceKey.create(Registries.ITEM, ACRef.parse(id))).value();
    }

    /** Whether some potion reacts to the item. */
    public static boolean isIngredient(Level level, ItemStack stack) {
        //? if >=1.21 {
        /*return /^? if >=26.4 {^//^level.recipeAccess().propertySet(RecipePropertySet.BREWING_REAGENTS).test(stack)^//^?} else {^/level.potionBrewing().isIngredient(stack)/^?}^/;
        *///?} else {
        return BrewingRecipeRegistry.isValidIngredient(stack);
        //?}
    }

    /** Whether the item has its place where the potions are. */
    public static boolean isInput(Level level, ItemStack stack) {
        //? if >=1.21 {
        /*return /^? if >=26.4 {^//^PotionIngredient.isPotionInput(stack, level.recipeAccess())^//^?} else {^/level.potionBrewing().isInput(stack)/^?}^/;
        *///?} else {
        return BrewingRecipeRegistry.isValidInput(stack);
        //?}
    }

    /** Whether the potion reacts to the ingredient. Only the server knows it for certain. */
    public static boolean hasMix(Level level, ItemStack potion, ItemStack ingredient) {
        //? if >=26.4 {
        /*return recipe(level, potion, ingredient).isPresent();
        *///?} else if >=1.21 {
        /*return level.potionBrewing().hasMix(potion, ingredient);
        *///?} else {
        return BrewingRecipeRegistry.hasOutput(potion, ingredient);
        //?}
    }

    /** What the potion becomes. */
    public static ItemStack mix(Level level, ItemStack ingredient, ItemStack potion) {
        //? if >=26.4 {
        /*return recipe(level, potion, ingredient).map(recipe -> recipe.assemble(new BrewingInput(potion, ingredient))).orElse(potion);
        *///?} else if >=1.21 {
        /*return level.potionBrewing().mix(ingredient, potion);
        *///?} else {
        return BrewingRecipeRegistry.getOutput(potion, ingredient);
        //?}
    }

    //? if >=26.4 {
    /*private static Optional<BrewingRecipe> recipe(Level level, ItemStack potion, ItemStack ingredient) {
        if (!(level instanceof ServerLevel server)) return Optional.empty();
        return server.recipeAccess().getRecipeFor(RecipeType.BREWING, new BrewingInput(potion, ingredient), server).map(RecipeHolder::value);
    }
    *///?}
}
