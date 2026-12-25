package com.shinoow.abyssalcraft.platform.machine;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

//? if >=26.1 {
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}

//? if forge {
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
//?} else {
/*import net.neoforged.neoforge.fluids.FluidStack;
*///?}

//? if >=26.1 {
/*import net.neoforged.neoforge.transfer.fluid.FluidUtil;
*///?} else if >=1.21 {
/*import net.neoforged.neoforge.fluids.FluidUtil;
*///?}

public final class MachineItemCompat {

    private MachineItemCompat() {}

    /** What is left of an item after a recipe has used it. */
    public static ItemStack craftingRemainder(ItemStack consumed) {
        //? if >=26.1 {
        /*ItemStackTemplate left = consumed.getItem().getCraftingRemainder(consumed);
        return left == null ? ItemStack.EMPTY : left.create();
        *///?} else {
        return consumed.hasCraftingRemainingItem() ? consumed.getCraftingRemainingItem() : ItemStack.EMPTY;
        //?}
    }

    public static Item bucket(ResourceLocation fluid) {
        Fluid held = BuiltInRegistries.FLUID.get(fluid);
        return /*? if >=26.4 {*//*BuiltInRegistries.ITEM.getValue(held.getBucket())*//*?} else {*/held.getBucket()/*?}*/;
    }

    /** How much of a fluid is in one item of the stack, in thousandths of a bucket. */
    public static int fluidAmount(ItemStack stack, ResourceLocation fluid) {
        if (stack.isEmpty()) return 0;
        if (stack.getItem() instanceof BucketItem bucket) {
            //? if >=26.4 {
            /*Fluid held = bucket.getContent();
            *///?} else if >=1.21 {
            /*Fluid held = bucket.content;
            *///?} else {
            Fluid held = bucket.getFluid();
            //?}
            return fluid.equals(BuiltInRegistries.FLUID.getKey(held)) ? 1000 : 0;
        }
        //? if >=26.1 {
        /*FluidStack content = FluidUtil.getFirstStackContained(stack);
        *///?} else {
        FluidStack content = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        //?}
        return fluid.equals(BuiltInRegistries.FLUID.getKey(content.getFluid())) ? content.getAmount() : 0;
    }
}
