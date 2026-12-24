package com.shinoow.abyssalcraft.dev.validation;


import com.shinoow.abyssalcraft.content.equipment.enchant.EnchantmentEffects;

/** Checks what the enchantments do at their levels. */
public final class EnchantmentSelfTest {

    private EnchantmentSelfTest() {}

    public static void run() {
        require(EnchantmentEffects.preventsKnockback(1) && !EnchantmentEffects.preventsKnockback(0),
            "iron_wall knockback contract changed");
        require(EnchantmentEffects.absorbsShadowDamage(1, true, true)
            && !EnchantmentEffects.absorbsShadowDamage(1, false, true)
            && EnchantmentEffects.shieldDamage(4.9F) == 8,
            "blinding_light block/durability contract changed");
        require(EnchantmentEffects.lightPierceBonus(1) == 2.5F
            && EnchantmentEffects.lightPierceBonus(5) == 12.5F,
            "light_pierce shadow bonus changed");
        require(EnchantmentEffects.multiRendRadius(1) == 3.0D
            && EnchantmentEffects.multiRendRadius(0) == 0.0D,
            "multi_rend radius contract changed");
        require(EnchantmentEffects.sappingDrainAmount(0, 0) == 1
            && EnchantmentEffects.sappingDrainAmount(3, 3) == 7,
            "sapping drain contract changed");

        System.out.println("RR_ENCHANTMENT_EFFECTS_OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR enchantment matrix failed: " + message);
    }
}
