package com.shinoow.abyssalcraft.content.material;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Ingots, gems, plates and the other plain crafting materials. */
public final class MaterialItems {

    private MaterialItems() {}

    /** {@code minecraft:item} registrar in the AbyssalCraft namespace for the material tier. */
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    /** Every material, in the order of the creative tab. */
    public static final List<Supplier<Item>> ALL = new ArrayList<>();

    private static final String[] NAMES = {
        "abyssalnite_ingot", "refined_coralium_ingot", "dreadium_ingot", "ethaxium_ingot", "tin_ingot",
        "abyssalnite_nugget", "refined_coralium_nugget", "dreadium_nugget", "ethaxium_nugget",
        "coralium_gem", "coralium_pearl", "chunk_of_coralium", "chunk_of_abyssalnite", "dreaded_chunk_of_abyssalnite",
        "dreaded_shard_of_abyssalnite",
        "coralium_brick", "ethaxium_brick", "methane", "nitre", "sulfur",
        "coralium_plate", "dreadium_plate", "shadow_fragment", "shadow_shard", "shadow_gem",
        "shard_of_oblivion", "dread_fragment", "carbon_cluster", "dense_carbon_cluster",
        "dread_cloth", "life_crystal", "eldritch_scale", "coin",
        "coralium_gem_cluster_2", "coralium_gem_cluster_3", "coralium_gem_cluster_4",
        "coralium_gem_cluster_5", "coralium_gem_cluster_6", "coralium_gem_cluster_7",
        "coralium_gem_cluster_8", "coralium_gem_cluster_9"
    };

    static {
        for (String name : NAMES) {
            ALL.add(ITEMS.register(name, () -> new Item(ItemCompat.properties())));
        }
    }
}
