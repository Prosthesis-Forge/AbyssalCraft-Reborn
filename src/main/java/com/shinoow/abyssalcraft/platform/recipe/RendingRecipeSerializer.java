package com.shinoow.abyssalcraft.platform.recipe;

import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeSerializer;

//? if forge {
import java.util.Optional;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import com.shinoow.abyssalcraft.platform.ACRef;
//?} else {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
*///?}

/** Reads and writes rending recipes. */
public final class RendingRecipeSerializer implements RecipeSerializer<RendingRecipe> {

    //? if >=1.21 {
    /*private static final MapCodec<RendingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("energy").forGetter(RendingRecipe::energy),
        TagKey.codec(Registries.ENTITY_TYPE).fieldOf("creatures").forGetter(RendingRecipe::creatures),
        ResourceKey.codec(Registries.DIMENSION).optionalFieldOf("dimension").forGetter(RendingRecipe::dimension),
        Codec.INT.fieldOf("amount").forGetter(RendingRecipe::amount),
        ItemStack.CODEC.fieldOf("result").forGetter(RendingRecipe::result)
    ).apply(instance, RendingRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, RendingRecipe> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, RendingRecipe::energy,
        ResourceLocation.STREAM_CODEC.map(RendingRecipeSerializer::creatures, TagKey::location), RendingRecipe::creatures,
        ByteBufCodecs.optional(ResourceKey.streamCodec(Registries.DIMENSION)), RendingRecipe::dimension,
        ByteBufCodecs.VAR_INT, RendingRecipe::amount,
        ItemStack.STREAM_CODEC, RendingRecipe::result,
        RendingRecipe::new);
    *///?}

    private static TagKey<EntityType<?>> creatures(ResourceLocation id) {
        return TagKey.create(Registries.ENTITY_TYPE, id);
    }

    //? if forge {
    @Override
    public RendingRecipe fromJson(ResourceLocation id, JsonObject json) {
        Optional<ResourceKey<Level>> dimension = json.has("dimension")
            ? Optional.of(ResourceKey.create(Registries.DIMENSION, ACRef.parse(GsonHelper.getAsString(json, "dimension"))))
            : Optional.empty();
        RendingRecipe recipe = new RendingRecipe(GsonHelper.getAsString(json, "energy"),
            creatures(ACRef.parse(GsonHelper.getAsString(json, "creatures"))), dimension, GsonHelper.getAsInt(json, "amount"),
            ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")));
        recipe.assignId(id);
        return recipe;
    }

    @Override
    public RendingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        RendingRecipe recipe = new RendingRecipe(buffer.readUtf(), creatures(buffer.readResourceLocation()),
            buffer.readOptional(source -> source.readResourceKey(Registries.DIMENSION)), buffer.readVarInt(), buffer.readItem());
        recipe.assignId(id);
        return recipe;
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, RendingRecipe recipe) {
        buffer.writeUtf(recipe.energy());
        buffer.writeResourceLocation(recipe.creatures().location());
        buffer.writeOptional(recipe.dimension(), FriendlyByteBuf::writeResourceKey);
        buffer.writeVarInt(recipe.amount());
        buffer.writeItem(recipe.result());
    }
    //?} else {
    /*@Override
    public MapCodec<RendingRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, RendingRecipe> streamCodec() {
        return STREAM_CODEC;
    }
    *///?}
}
