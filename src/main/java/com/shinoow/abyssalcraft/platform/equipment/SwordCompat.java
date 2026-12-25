package com.shinoow.abyssalcraft.platform.equipment;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.ArrayList;
import java.util.function.Consumer;
*///?} else {
import net.minecraft.world.item.SwordItem;
//?}

//? if >=1.21 {
/*import net.minecraft.world.item.Item;
*///?}

/** A sword, which may have effects of its own. */
public class SwordCompat extends /*? if >=26.1 {*//*Item*//*?} else {*/SwordItem/*?}*/ {

    //? if <26.1 {
    private final boolean enchantable;
    //?}

    protected SwordCompat(ToolCompat.Material material, int damage, float speed, Properties properties) {
        //? if >=26.1 {
        /*super(material.enchantable ? properties.sword(material.kind, damage, speed)
            : properties.sword(material.kind, damage, speed).component(DataComponents.ENCHANTABLE, null));
        *///?} else if >=1.21 {
        /*super(material.kind, properties.attributes(createAttributes(material.kind, damage, speed)));
        *///?} else {
        super(material.kind, damage, speed, properties);
        //?}
        //? if <26.1 {
        enchantable = material.enchantable;
        //?}
    }

    /** Every tick on the server while the sword is in the main hand. */
    protected void whileHeld(ItemStack stack, LivingEntity holder) {}

    /** After a hit; the target may be dead. */
    protected void afterHit(ItemStack stack, LivingEntity target) {}

    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {}

    //? if >=26.1 {
    /*@Override
    public final void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND && entity instanceof LivingEntity holder) whileHeld(stack, holder);
    }

    @Override
    public final void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
                                      TooltipFlag flag) {
        List<Component> lines = new ArrayList<>();
        appendTooltip(stack, lines, flag);
        lines.forEach(tooltip);
    }
    *///?} else {
    @Override
    public final boolean isEnchantable(ItemStack stack) {
        return enchantable && super.isEnchantable(stack);
    }

    @Override
    public final void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide() && selected && entity instanceof LivingEntity holder) whileHeld(stack, holder);
    }

    @Override
    public final void appendHoverText(ItemStack stack, /*? if >=1.21 {*//*Item.TooltipContext context*//*?} else {*/Level level/*?}*/,
                                      List<Component> tooltip, TooltipFlag flag) {
        appendTooltip(stack, tooltip, flag);
    }
    //?}

    //? if >=1.21 {
    /*@Override
    public final void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        afterHit(stack, target);
    }
    *///?} else {
    @Override
    public final boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        afterHit(stack, target);
        return result;
    }
    //?}
}
