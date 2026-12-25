package com.shinoow.abyssalcraft.content.equipment.data;

import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The item tags of tools and armour, by which the game finds the enchantments that fit them. */
public final class EquipmentTags {

    private static final String[] TOOLS = {"darkstone", "abyssalnite", "refined_coralium", "dreadium", "ethaxium"};
    private static final String[] ARMOR = {"abyssalnite", "dreaded_abyssalnite", "refined_coralium", "plated_coralium",
        "depths", "dreadium", "dreadium_samurai", "ethaxium"};

    private EquipmentTags() {}

    public static void write(Tags tags) {
        for (String tier : TOOLS) {
            for (String tool : new String[] {"pickaxe", "axe", "shovel", "hoe", "sword"}) {
                tags.item("minecraft:" + tool + "s", tier + "_" + tool);
            }
        }
        tags.item("minecraft:swords", "dreadium_katana");
        for (String material : ARMOR) {
            tags.item("minecraft:head_armor", material + "_helmet");
            tags.item("minecraft:chest_armor", material + "_chestplate");
            tags.item("minecraft:leg_armor", material + "_leggings");
            tags.item("minecraft:foot_armor", material + "_boots");
        }
        tags.item("repairs/darkstone", "darkstone_cobblestone");
        tags.item("repairs/abyssalnite", "abyssalnite_ingot");
        tags.item("repairs/dreaded_abyssalnite", "dreaded_shard_of_abyssalnite");
        tags.item("repairs/refined_coralium", "refined_coralium_ingot");
        tags.item("repairs/plated_coralium", "coralium_plate");
        tags.item("repairs/depths", "coralium_gem_cluster_9");
        tags.item("repairs/dreadium", "dreadium_ingot");
        tags.item("repairs/dreadium_samurai", "dreadium_plate");
        tags.item("repairs/dreadium_katana", "crystal_dreadium");
        tags.item("repairs/ethaxium", "ethaxium_ingot");
        tags.item("repairs/cudgel", "minecraft:bone");
        tags.item("repairs/soulreaper", "shadow_gem");
        tags.item("minecraft:enchantable/bow", "coralium_longbow");
        tags.item("minecraft:enchantable/durability", "coralium_longbow");
        tags.item("enchantable/staff_of_rending", "staff_of_rending", "abyssal_wasteland_staff_of_rending",
            "dreadlands_staff_of_rending", "omothol_staff_of_rending");
    }
}
