package com.shinoow.abyssalcraft.platform.recipe;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.ShapedRecipe;
//?}

//? if >=26.1 {
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}

/**
 * The items that a recipe makes. Newer versions of the game read recipes before they know everything about the items, so
 * there the stack is made when it is asked for the first time.
 */
public final class RecipeResult {

    //? if >=26.1 {
    /*public static final Codec<RecipeResult> CODEC = ItemStackTemplate.CODEC.xmap(RecipeResult::new, result -> result.template);

    private final ItemStackTemplate template;
    private volatile ItemStack stack;

    private RecipeResult(ItemStackTemplate template) {
        this.template = template;
    }

    public static RecipeResult of(ItemStack stack) {
        return new RecipeResult(ItemStackTemplate.fromNonEmptyStack(stack));
    }

    /^* For looking only. ^/
    public ItemStack stack() {
        if (stack == null) stack = template.create();
        return stack;
    }
    *///?} else {
    public static final Codec<RecipeResult> CODEC =
        /*? if >=1.21 {*//*ItemStack.CODEC*//*?} else {*/ExtraCodecs.JSON.flatXmap(RecipeResult::read, RecipeResult::write)/*?}*/
            .xmap(RecipeResult::new, RecipeResult::stack);

    private final ItemStack stack;

    private RecipeResult(ItemStack stack) {
        this.stack = stack;
    }

    public static RecipeResult of(ItemStack stack) {
        return new RecipeResult(stack);
    }

    /** For looking only. */
    public ItemStack stack() {
        return stack;
    }
    //?}

    //? if forge {
    private static DataResult<ItemStack> read(JsonElement json) {
        try {
            return DataResult.success(ShapedRecipe.itemStackFromJson(json.getAsJsonObject()));
        } catch (RuntimeException exception) {
            return DataResult.error(exception::getMessage);
        }
    }

    private static DataResult<JsonElement> write(ItemStack stack) {
        JsonObject json = new JsonObject();
        json.addProperty("item", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        json.addProperty("count", stack.getCount());
        if (stack.hasTag()) json.addProperty("nbt", stack.getTag().toString());
        return DataResult.success(json);
    }
    //?}
}
