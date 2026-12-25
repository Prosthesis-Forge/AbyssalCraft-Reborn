package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** An arrow that is picked up as a normal arrow. */
public abstract class ArrowCompat extends AbstractArrow {

    protected ArrowCompat(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    /** An arrow in front of {@code shooter}. From 1.21 on it carries the enchantments of {@code bow}. */
    protected ArrowCompat(EntityType<? extends AbstractArrow> type, LivingEntity shooter, ItemStack bow) {
        //? if >=1.21 {
        /*super(type, shooter, shooter.level(), new ItemStack(Items.ARROW), bow);
        *///?} else {
        super(type, shooter, shooter.level());
        //?}
    }

    //? if >=1.21 {
    /*@Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }
    *///?} else {
    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(Items.ARROW);
    }
    //?}
}
