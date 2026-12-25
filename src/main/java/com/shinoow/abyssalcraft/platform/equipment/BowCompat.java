package com.shinoow.abyssalcraft.platform.equipment;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A bow that shoots its own kind of arrow, whatever arrow it uses up. */
public abstract class BowCompat extends BowItem {

    protected BowCompat(Properties properties) {
        super(properties/*? if >=26.1 {*//*.enchantable(1)*//*?}*/);
    }

    /** The arrow in front of {@code shooter}; the bow gives it speed, critical hits and pickup rules. */
    protected abstract AbstractArrow createArrow(LivingEntity shooter, ItemStack bow);

    //? if >=1.21 {
    /*@Override
    protected final Projectile createProjectile(Level level, LivingEntity shooter, ItemStack bow, ItemStack ammunition,
                                                boolean critical) {
        AbstractArrow arrow = createArrow(shooter, bow);
        arrow.setCritArrow(critical);
        return arrow;
    }
    *///?} else {
    @Override
    public final AbstractArrow customArrow(AbstractArrow arrow) {
        return arrow.getOwner() instanceof LivingEntity shooter ? createArrow(shooter, shooter.getUseItem()) : arrow;
    }
    //?}
}
