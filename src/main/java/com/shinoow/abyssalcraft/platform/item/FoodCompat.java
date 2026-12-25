package com.shinoow.abyssalcraft.platform.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

//? if >=1.21 {
/*import net.minecraft.core.component.DataComponents;
*///?}

/** Food values. */
public final class FoodCompat {

    private FoodCompat() {}

    /** A simple food component: hunger restored ({@code nutrition}) and its {@code saturation} modifier. */
    public static FoodProperties food(int nutrition, float saturation) {
        FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(nutrition);
        //? if >=1.21 {
        /*builder.saturationModifier(saturation);
        *///?} else {
        builder.saturationMod(saturation);
        //?}
        return builder.build();
    }

    /** Whether the stack carries a food component in this Minecraft version. */
    public static boolean isFood(ItemStack stack) {
        //? if >=1.21 {
        /*return stack.get(DataComponents.FOOD) != null;
        *///?} else {
        return stack.isEdible();
        //?}
    }
}
