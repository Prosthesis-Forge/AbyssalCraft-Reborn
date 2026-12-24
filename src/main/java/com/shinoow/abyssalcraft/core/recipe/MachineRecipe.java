package com.shinoow.abyssalcraft.core.recipe;

import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;
import com.shinoow.abyssalcraft.platform.recipe.MachineRecipeSerializer;

/** What a machine makes of one item, with a tool if the recipe asks for one. {@code experience} counts per item made. */
public final class MachineRecipe extends DataRecipeCompat {

    public static final int USUAL_TIME = 200;

    /** The recipes of one sort of machine. */
    public static final class Kind {

        private final String name;
        private final Supplier<RecipeType<MachineRecipe>> type;
        private final Supplier<RecipeSerializer<MachineRecipe>> serializer;

        Kind(String name) {
            this.name = name;
            this.type = ModRecipes.RECIPE_TYPES.register(name, () -> RecipeType.simple(ACRef.id(name)));
            this.serializer = ModRecipes.RECIPE_SERIALIZERS.register(name, () -> new MachineRecipeSerializer(this));
        }

        public String name() {
            return name;
        }

        public RecipeType<MachineRecipe> type() {
            return type.get();
        }
    }

    private final Kind kind;
    private final Ingredient input;
    private final Optional<Ingredient> tool;
    private final ItemStack secondaryResult;
    private final float experience;
    private final int time;

    public MachineRecipe(Kind kind, Ingredient input, Optional<Ingredient> tool, ItemStack result,
                         ItemStack secondaryResult, float experience, int time) {
        super(result);
        if (result.isEmpty()) throw new IllegalArgumentException("A recipe of a machine must have a result");
        if (experience < 0.0F) throw new IllegalArgumentException("The experience must not be negative");
        if (time <= 0) throw new IllegalArgumentException("The time must be positive");
        this.kind = kind;
        this.input = input;
        this.tool = tool;
        this.secondaryResult = secondaryResult;
        this.experience = experience;
        this.time = time;
    }

    public Ingredient input() {
        return input;
    }

    public Optional<Ingredient> tool() {
        return tool;
    }

    /** What the machine makes besides the result, or an empty stack. */
    public ItemStack secondaryResult() {
        return secondaryResult;
    }

    public float experience() {
        return experience;
    }

    public int time() {
        return time;
    }

    public boolean matches(ItemStack stack, ItemStack helper) {
        return input.test(stack) && (tool.isEmpty() || tool.get().test(helper));
    }

    @Override
    public RecipeType<?> getType() {
        return kind.type.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return kind.serializer.get();
    }
}
