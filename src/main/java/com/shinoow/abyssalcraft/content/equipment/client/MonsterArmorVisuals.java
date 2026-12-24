package com.shinoow.abyssalcraft.content.equipment.client;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ArmorRenderCompat;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;

import java.util.function.BiFunction;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Chooses the armor textures of the creatures whose bodies need armor of their own shape. */
public final class MonsterArmorVisuals {

    private MonsterArmorVisuals() {}

    /** The textures for a shape, or null for an item that is no armor for the slot. */
    public static BiFunction<ItemStack, EquipmentSlot, CreatureLook.ArmorSkin> of(String shape) {
        String root = "textures/armor/" + shape + "/";
        return (stack, slot) -> ArmorRenderCompat.isArmor(stack, slot) ? skin(root, stack, slot) : null;
    }

    private static CreatureLook.ArmorSkin skin(String root, ItemStack stack, EquipmentSlot slot) {
        String material = material(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
        String layer = slot == EquipmentSlot.LEGS ? "_2" : "_1";
        return switch (material) {
            case "leather" -> new CreatureLook.ArmorSkin(ACRef.id(root + "leather" + layer + ".png"),
                ACRef.id(root + "leather" + layer + "_overlay.png"), ArmorRenderCompat.leatherColor(stack));
            case "chainmail" -> new CreatureLook.ArmorSkin(ACRef.id(root + "chainmail" + layer + ".png"), null, 0xFFFFFF);
            case "iron" -> new CreatureLook.ArmorSkin(ACRef.id(root + "base" + layer + ".png"), null, 0xFFFFFF);
            default -> new CreatureLook.ArmorSkin(ACRef.id(root + "base" + layer + ".png"),
                ACRef.id(root + "base" + layer + "_overlay.png"), materialColor(material));
        };
    }

    private static String material(String path) {
        for (String material : new String[] {
            "dreaded_abyssalnite", "dreadium_samurai", "refined_coralium", "plated_coralium", "abyssalnite",
            "chainmail", "leather", "diamond", "netherite", "ethaxium", "dreadium", "depths", "golden", "iron"
        }) {
            if (path.startsWith(material + "_")) return material;
        }
        return path;
    }

    private static int materialColor(String material) {
        return switch (material) {
            case "golden" -> 0xF3CC3E;
            case "diamond" -> 0x4BFBEA;
            case "netherite" -> 0x4D494D;
            case "abyssalnite" -> 0x4A1C89;
            case "dreaded_abyssalnite" -> 0x5E0C3F;
            case "dreadium", "dreadium_samurai" -> 0x880101;
            case "refined_coralium", "plated_coralium", "depths" -> 0x067047;
            case "ethaxium" -> 0xADC3AC;
            default -> 0xFFFFFF;
        };
    }
}
