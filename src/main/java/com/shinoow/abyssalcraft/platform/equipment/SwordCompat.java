package com.shinoow.abyssalcraft.platform.equipment;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A sword with effects of its own, written the same way on every Minecraft version. */
public abstract class SwordCompat extends SwordItem {

    protected SwordCompat(Tier tier, int damage, float speed, Properties properties) {
        //? if >=1.21 {
        /*super(tier, properties.attributes(createAttributes(tier, damage, speed)));
        *///?} else {
        super(tier, damage, speed, properties);
        //?}
    }

    /** Every tick on the server while the sword is in the main hand. */
    protected void whileHeld(ItemStack stack, LivingEntity holder) {}

    /** After a hit; the target may be dead. */
    protected void afterHit(ItemStack stack, LivingEntity target) {}

    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {}

    @Override
    public final void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide() && selected && entity instanceof LivingEntity holder) whileHeld(stack, holder);
    }

    //? if >=1.21 {
    /*@Override
    public final void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        afterHit(stack, target);
    }

    @Override
    public final void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                      TooltipFlag flag) {
        appendTooltip(stack, tooltip, flag);
    }
    *///?} else {
    @Override
    public final boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        afterHit(stack, target);
        return result;
    }

    @Override
    public final void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        appendTooltip(stack, tooltip, flag);
    }
    //?}
}
