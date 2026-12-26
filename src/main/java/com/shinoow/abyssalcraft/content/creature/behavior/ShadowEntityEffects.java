package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalDate;

/** What all shadow creatures share: their particles, and the pumpkins that they wear at Halloween. */
public final class ShadowEntityEffects {

    private ShadowEntityEffects() {}

    /** Smoke comes off a shadow: a little of it in the dark, and the more the lighter it is where the shadow stands. */
    public static void tickParticles(LivingEntity entity) {
        if (!entity.level().isClientSide() || !ACConfig.particleEntity.get()) return;
        float light = Math.max(0.0F, entity.getLightLevelDependentMagicValue());
        for (float left = 0.4F + light * 2.0F; left > 0.0F; left--) {
            if (entity.getRandom().nextFloat() >= left) continue;
            entity.level().addParticle(ParticleTypes.SMOKE,
                entity.getX() + (entity.getRandom().nextDouble() - 0.5D) * entity.getBbWidth(),
                entity.getY() + entity.getRandom().nextDouble() * entity.getBbHeight(),
                entity.getZ() + (entity.getRandom().nextDouble() - 0.5D) * entity.getBbWidth(),
                0.0D, light * 0.04D, 0.0D);
        }
    }

    public static void equipHalloweenHead(LivingEntity entity) {
        if (!entity.getItemBySlot(EquipmentSlot.HEAD).isEmpty() || entity.getRandom().nextFloat() >= 0.25F) return;
        LocalDate date = LocalDate.now();
        if (date.getMonthValue() != 10 || date.getDayOfMonth() != 31) return;
        entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(
            entity.getRandom().nextFloat() < 0.1F ? Items.JACK_O_LANTERN : Items.CARVED_PUMPKIN));
        if (entity instanceof Mob mob) mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
    }
}
