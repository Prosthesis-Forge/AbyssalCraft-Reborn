package com.shinoow.abyssalcraft.platform.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Wears off tools and armour. */
public final class DurabilityCompat {

    private DurabilityCompat() {}

    public static void damage(ItemStack stack, int amount, LivingEntity wearer, EquipmentSlot slot) {
        if (stack.isEmpty() || amount <= 0) return;
        //? if <1.21 {
        stack.hurtAndBreak(amount, wearer, entity -> entity.broadcastBreakEvent(slot));
        //?} else {
        /*if (wearer.level() instanceof ServerLevel level) {
            stack.hurtAndBreak(amount, level, wearer, item -> wearer.onEquippedItemBroken(item, slot));
        }
        *///?}
    }

    public static void damageHeld(ItemStack stack, int amount, LivingEntity wearer, InteractionHand hand) {
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        damage(stack, amount, wearer, slot);
    }

    /** Wears off a tool that nobody holds. It is gone when it breaks. */
    public static void wear(ItemStack stack, int amount, ServerLevel level) {
        //? if <1.21 {
        if (stack.hurt(amount, level.random, null)) {
            stack.shrink(1);
            stack.setDamageValue(0);
        }
        //?} else {
        /*stack.hurtAndBreak(amount, level, (LivingEntity) null, item -> {});
        *///?}
    }
}
