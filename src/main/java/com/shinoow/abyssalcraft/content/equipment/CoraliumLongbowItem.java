package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.content.creature.projectile.CoraliumArrow;
import com.shinoow.abyssalcraft.platform.equipment.BowCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;

/** Turns any arrow into a coralium arrow. */
public final class CoraliumLongbowItem extends BowCompat {

    public CoraliumLongbowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected AbstractArrow createArrow(LivingEntity shooter, ItemStack bow) {
        return new CoraliumArrow(shooter, bow);
    }
}
