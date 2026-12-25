package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

//? if >=26.1 {
/*import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
*///?} else {
import net.minecraft.world.item.ArmorItem;
//?}

//? if >=1.21 {
/*import net.minecraft.world.item.component.DyedItemColor;
*///?} else {
import net.minecraft.world.item.DyeableLeatherItem;
//?}

/** What drawn armor asks its items. */
public final class ArmorRenderCompat {

    private static final int DEFAULT_LEATHER_COLOR = 0xA06540;

    private ArmorRenderCompat() {}

    /** Whether the item is drawn as armor when it is worn in this slot. */
    public static boolean isArmor(ItemStack stack, EquipmentSlot slot) {
        //? if >=26.1 {
        /*return HumanoidArmorLayer.shouldRender(stack, slot);
        *///?} else {
        return stack.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() == slot;
        //?}
    }

    /** The RGB colour of leather armor, dyed or not. */
    public static int leatherColor(ItemStack stack) {
        //? if >=1.21 {
        /*return DyedItemColor.getOrDefault(stack, DEFAULT_LEATHER_COLOR) & 0xFFFFFF;
        *///?} else {
        return stack.getItem() instanceof DyeableLeatherItem item ? item.getColor(stack) : DEFAULT_LEATHER_COLOR;
        //?}
    }
}
