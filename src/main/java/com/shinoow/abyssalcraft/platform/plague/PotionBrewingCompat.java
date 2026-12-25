package com.shinoow.abyssalcraft.platform.plague;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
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

//? if >=1.21 {
/*import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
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

    public static void attach(IEventBus modBus, List<Mix> mixes) {
        //? if >=1.21 {
        /*EventBuses.game().addListener((RegisterBrewingRecipesEvent event) -> mixes.forEach(mix ->
            event.getBuilder().addMix(potion(mix.from()), item(mix.ingredient()), potion(mix.to()))));
        *///?} else {
        LifecycleCompat.onSetup(modBus, () -> mixes.forEach(PotionBrewingCompat::add));
        //?}
    }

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
        /*return level.potionBrewing().isIngredient(stack);
        *///?} else {
        return BrewingRecipeRegistry.isValidIngredient(stack);
        //?}
    }

    /** Whether the item has its place where the potions are. */
    public static boolean isInput(Level level, ItemStack stack) {
        //? if >=1.21 {
        /*return level.potionBrewing().isInput(stack);
        *///?} else {
        return BrewingRecipeRegistry.isValidInput(stack);
        //?}
    }

    public static boolean hasMix(Level level, ItemStack potion, ItemStack ingredient) {
        //? if >=1.21 {
        /*return level.potionBrewing().hasMix(potion, ingredient);
        *///?} else {
        return BrewingRecipeRegistry.hasOutput(potion, ingredient);
        //?}
    }

    /** What the potion becomes. */
    public static ItemStack mix(Level level, ItemStack ingredient, ItemStack potion) {
        //? if >=1.21 {
        /*return level.potionBrewing().mix(ingredient, potion);
        *///?} else {
        return BrewingRecipeRegistry.getOutput(potion, ingredient);
        //?}
    }
}
