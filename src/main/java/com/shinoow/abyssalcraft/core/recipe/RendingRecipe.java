package com.shinoow.abyssalcraft.core.recipe;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/** An energy that staffs of rending draw from creatures, in one dimension or in all, and what a full store turns into. */
public final class RendingRecipe extends DataRecipeCompat {

    private final String energy;
    private final TagKey<EntityType<?>> creatures;
    private final Optional<ResourceKey<Level>> dimension;
    private final int amount;

    public RendingRecipe(String energy, TagKey<EntityType<?>> creatures, Optional<ResourceKey<Level>> dimension,
                         int amount, ItemStack result) {
        super(result);
        if (amount <= 0) throw new IllegalArgumentException("The amount of energy must be positive");
        this.energy = energy;
        this.creatures = creatures;
        this.dimension = dimension;
        this.amount = amount;
    }

    /** All energies, always in the same order. */
    public static List<RendingRecipe> all(Level level) {
        return entriesOfType(level, ModRecipes.RENDING.get()).stream()
            .sorted(Comparator.comparing(Entry::id)).map(Entry::value).toList();
    }

    public String energy() {
        return energy;
    }

    public Component energyName() {
        return Component.translatable("rending.abyssalcraft." + energy);
    }

    public TagKey<EntityType<?>> creatures() {
        return creatures;
    }

    public Optional<ResourceKey<Level>> dimension() {
        return dimension;
    }

    /** How much energy makes one result. */
    public int amount() {
        return amount;
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.RENDING.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.RENDING_SERIALIZER.get();
    }
}
