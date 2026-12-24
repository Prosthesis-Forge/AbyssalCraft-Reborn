package com.shinoow.abyssalcraft.content.equipment.enchant;

import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** What the enchantments do. */
public final class EnchantmentEffects {

    private static final int INFECTION_TICKS = 100;

    private EnchantmentEffects() {}

    public static boolean preventsKnockback(LivingEntity entity) {
        return preventsKnockback(level(entity.getItemBySlot(EquipmentSlot.CHEST), "iron_wall"));
    }

    public static boolean preventsKnockback(int level) {
        return level > 0;
    }

    public static float modifyDamage(LivingEntity victim, DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker && CreatureKinds.isShadow(victim)) {
            int lightPierce = level(attacker.getMainHandItem(), "light_pierce");
            amount += lightPierceBonus(lightPierce);
        }
        if (amount > 0.0F && source.is(ACDamageTypes.SHADOW)) {
            ItemStack shield = victim.getUseItem();
            if (absorbsShadowDamage(level(shield, "blinding_light"), victim.isBlocking(),
                    victim.isDamageSourceBlocked(source))) {
                DurabilityCompat.damageHeld(shield, shieldDamage(amount), victim, victim.getUsedItemHand());
                return 0.0F;
            }
        }
        return amount;
    }

    /** Passes a plague on with a blow of an infused weapon. */
    public static void infect(LivingEntity victim, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty()) return;
        if (level(weapon, "coralium_infusion") > 0 && !EffectHooks.isCoraliumImmune(victim)) {
            victim.addEffect(MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, INFECTION_TICKS, 0));
        }
        if (level(weapon, "dread_infusion") > 0 && !EffectHooks.isDreadImmune(victim)) {
            victim.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, INFECTION_TICKS, 0));
        }
    }

    public static float lightPierceBonus(int level) {
        return Math.max(0, Math.min(5, level)) * 2.5F;
    }

    public static int shieldDamage(float amount) {
        return Math.max(1, (int) amount * 2);
    }

    public static boolean absorbsShadowDamage(int level, boolean blocking, boolean blockedSource) {
        return level > 0 && blocking && blockedSource;
    }

    public static int sappingDrainAmount(int tier, int level) {
        return tier + 1 + Math.max(0, Math.min(3, level));
    }

    public static double multiRendRadius(int level) {
        return level > 0 ? 3.0D : 0.0D;
    }

    private static int level(ItemStack stack, String id) {
        return EnchantmentDataCompat.read(stack).getOrDefault(ACRef.id(id), 0);
    }
}