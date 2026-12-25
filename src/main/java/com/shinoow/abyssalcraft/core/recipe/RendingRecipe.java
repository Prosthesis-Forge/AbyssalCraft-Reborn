package com.shinoow.abyssalcraft.core.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipe;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import com.shinoow.abyssalcraft.platform.recipe.RecipeResult;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** An energy that staffs of rending draw from creatures, in one dimension or in all, and what a full store turns into. */
public final class RendingRecipe extends DataRecipe {

    static final MapCodec<RendingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("energy").forGetter(RendingRecipe::energy),
        TagKey.codec(Registries.ENTITY_TYPE).fieldOf("creatures").forGetter(RendingRecipe::creatures),
        ResourceKey.codec(Registries.DIMENSION).optionalFieldOf("dimension").forGetter(RendingRecipe::dimension),
        ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(RendingRecipe::amount),
        RecipeResult.CODEC.fieldOf("result").forGetter(RendingRecipe::made)
    ).apply(instance, RendingRecipe::new));

    private final String energy;
    private final TagKey<EntityType<?>> creatures;
    private final Optional<ResourceKey<Level>> dimension;
    private final int amount;

    public RendingRecipe(String energy, TagKey<EntityType<?>> creatures, Optional<ResourceKey<Level>> dimension,
                         int amount, RecipeResult result) {
        super(ModRecipes.RENDING, result);
        this.energy = energy;
        this.creatures = creatures;
        this.dimension = dimension;
        this.amount = amount;
    }

    /** All energies, always in the same order. */
    public static List<RendingRecipe> all(Level level) {
        return ModRecipes.RENDING.entries(level).stream()
            .sorted(Comparator.comparing(RecipeKind.Entry::id)).map(RecipeKind.Entry::recipe).toList();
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
}
