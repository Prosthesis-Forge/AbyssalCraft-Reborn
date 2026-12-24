package com.shinoow.abyssalcraft.content.equipment.enchant;

import com.shinoow.abyssalcraft.platform.ACRef;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ACEnchantments {

    private ACEnchantments() {}

    public static final ResourceKey<Enchantment> BLINDING_LIGHT = key("blinding_light");
    public static final ResourceKey<Enchantment> IRON_WALL = key("iron_wall");
    public static final ResourceKey<Enchantment> LIGHT_PIERCE = key("light_pierce");
    public static final ResourceKey<Enchantment> MULTI_REND = key("multi_rend");
    public static final ResourceKey<Enchantment> SAPPING = key("sapping");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, ACRef.id(name));
    }
}
