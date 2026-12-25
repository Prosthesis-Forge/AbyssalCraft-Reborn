package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.equipment.ArmorCompat;
import com.shinoow.abyssalcraft.platform.equipment.ArmorCompat.Material;
import com.shinoow.abyssalcraft.platform.equipment.ArmorCompat.Part;
import com.shinoow.abyssalcraft.platform.equipment.ArmorCompat.Visual;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The eight armor sets. */
public final class ArmorItems {

    private ArmorItems() {}

    /** {@code minecraft:item} registrar in the AbyssalCraft namespace for armor. */
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    /** Every registered armor piece, in registration order (for datagen / creative fill). */
    public static final List<Supplier<Item>> ALL = new ArrayList<>();

    /** The names of the materials. */
    public static final List<String> MATERIALS = new ArrayList<>();

    static {
        // Name, durability, defense of boots, leggings, chestplate and helmet, enchantment value and toughness.
        set("abyssalnite", 35, 3, 6, 8, 3, 13, 1.0F, Visual.STANDARD);
        set("dreaded_abyssalnite", 36, 3, 6, 8, 3, 15, 1.0F, Visual.STANDARD);
        set("refined_coralium", 37, 3, 6, 8, 3, 14, 1.0F, Visual.STANDARD);
        set("plated_coralium", 55, 4, 7, 9, 4, 14, 3.0F, Visual.STANDARD);
        set("depths", 33, 3, 6, 8, 3, 25, 1.5F, Visual.DEPTHS);
        set("dreadium", 40, 3, 6, 8, 3, 15, 1.0F, Visual.STANDARD);
        set("dreadium_samurai", 45, 3, 6, 8, 3, 20, 1.5F, Visual.DREADIUM_SAMURAI);
        set("ethaxium", 50, 3, 6, 8, 3, 25, 2.0F, Visual.STANDARD);
    }

    private static void set(String name, int durability, int boots, int leggings, int chestplate, int helmet, int enchantValue,
                            float toughness, Visual visual) {
        MATERIALS.add(name);
        Material material = new Material(name, durability, boots, leggings, chestplate, helmet, enchantValue, toughness, visual);
        for (Part part : Part.values()) {
            ALL.add(ITEMS.register(name + "_" + part.id(), () -> ArmorCompat.piece(material, part, ItemCompat.properties())));
        }
    }
}
