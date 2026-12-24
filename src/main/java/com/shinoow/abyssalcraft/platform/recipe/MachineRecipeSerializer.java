package com.shinoow.abyssalcraft.platform.recipe;

import com.shinoow.abyssalcraft.core.recipe.MachineRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.Optional;

//? if forge {
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.ShapedRecipe;
//?} else {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
*///?}

/** Reads and writes the recipes of one kind of machine. */
public final class MachineRecipeSerializer implements RecipeSerializer<MachineRecipe> {

    private final MachineRecipe.Kind kind;

    //? if >=1.21 {
    /*private final MapCodec<MachineRecipe> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(MachineRecipe::input),
        Ingredient.CODEC_NONEMPTY.optionalFieldOf("tool").forGetter(MachineRecipe::tool),
        ItemStack.CODEC.fieldOf("result").forGetter(MachineRecipe::result),
        ItemStack.CODEC.optionalFieldOf("secondary_result", ItemStack.EMPTY).forGetter(MachineRecipe::secondaryResult),
        Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(MachineRecipe::experience),
        Codec.INT.optionalFieldOf("time", MachineRecipe.USUAL_TIME).forGetter(MachineRecipe::time)
    ).apply(instance, this::recipe));

    private final StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec = StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC, MachineRecipe::input,
        ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), MachineRecipe::tool,
        ItemStack.STREAM_CODEC, MachineRecipe::result,
        ItemStack.OPTIONAL_STREAM_CODEC, MachineRecipe::secondaryResult,
        ByteBufCodecs.FLOAT, MachineRecipe::experience,
        ByteBufCodecs.VAR_INT, MachineRecipe::time,
        this::recipe);
    *///?}

    public MachineRecipeSerializer(MachineRecipe.Kind kind) {
        this.kind = kind;
    }

    private MachineRecipe recipe(Ingredient input, Optional<Ingredient> tool, ItemStack result, ItemStack secondaryResult,
                                 float experience, int time) {
        return new MachineRecipe(kind, input, tool, result, secondaryResult, experience, time);
    }

    //? if forge {
    @Override
    public MachineRecipe fromJson(ResourceLocation id, JsonObject json) {
        Optional<Ingredient> tool = json.has("tool")
            ? Optional.of(Ingredient.fromJson(json.get("tool"))) : Optional.empty();
        MachineRecipe recipe = recipe(Ingredient.fromJson(json.get("input")), tool, stack(json, "result"),
            json.has("secondary_result") ? stack(json, "secondary_result") : ItemStack.EMPTY,
            GsonHelper.getAsFloat(json, "experience", 0.0F), GsonHelper.getAsInt(json, "time", MachineRecipe.USUAL_TIME));
        recipe.assignId(id);
        return recipe;
    }

    private static ItemStack stack(JsonObject json, String key) {
        return ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, key));
    }

    @Override
    public MachineRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        MachineRecipe recipe = recipe(Ingredient.fromNetwork(buffer), buffer.readOptional(Ingredient::fromNetwork),
            buffer.readItem(), buffer.readItem(), buffer.readFloat(), buffer.readVarInt());
        recipe.assignId(id);
        return recipe;
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, MachineRecipe recipe) {
        recipe.input().toNetwork(buffer);
        buffer.writeOptional(recipe.tool(), (target, tool) -> tool.toNetwork(target));
        buffer.writeItem(recipe.result());
        buffer.writeItem(recipe.secondaryResult());
        buffer.writeFloat(recipe.experience());
        buffer.writeVarInt(recipe.time());
    }
    //?} else {
    /*@Override
    public MapCodec<MachineRecipe> codec() {
        return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec() {
        return streamCodec;
    }
    *///?}
}
