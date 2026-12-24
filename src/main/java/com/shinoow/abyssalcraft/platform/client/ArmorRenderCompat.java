package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/** The parts of drawing worn armor that differ between Minecraft versions. */
public final class ArmorRenderCompat {

    private static final int DEFAULT_LEATHER_COLOR = 0xA06540;

    private ArmorRenderCompat() {}

    public static VertexConsumer armorBuffer(MultiBufferSource buffers, RenderType renderType, boolean foil) {
        //? if >=1.21 {
        /*return ItemRenderer.getArmorFoilBuffer(buffers, renderType, foil);
        *///?} else {
        return ItemRenderer.getArmorFoilBuffer(buffers, renderType, false, foil);
        //?}
    }

    /** Whether the item is drawn as armor when it is worn in this slot. */
    public static boolean isArmor(ItemStack stack, EquipmentSlot slot) {
        return stack.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() == slot;
    }

    /** The RGB colour of leather armor, dyed or not. */
    public static int leatherColor(ItemStack stack) {
        //? if >=1.21 {
        /*return net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, DEFAULT_LEATHER_COLOR);
        *///?} else {
        return stack.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem dyeable
            ? dyeable.getColor(stack) : DEFAULT_LEATHER_COLOR;
        //?}
    }
}
