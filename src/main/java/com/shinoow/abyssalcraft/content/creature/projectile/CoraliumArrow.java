package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.ArrowCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** The arrow of the coralium longbow, which infects its target with the coralium plague. */
public class CoraliumArrow extends ArrowCompat {

    public CoraliumArrow(EntityType<? extends CoraliumArrow> type, Level level) {
        super(type, level);
    }

    public CoraliumArrow(LivingEntity shooter, ItemStack bow) {
        super(ProjectileEntities.CORALIUM_ARROW.get(), shooter, bow);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity victim = result.getEntity();
        int cooldown = DamageCompat.cooldown(victim);
        super.onHitEntity(result);
        if (!level().isClientSide() && DamageCompat.cooldown(victim) != cooldown) Infection.coralium(victim);
    }
}
