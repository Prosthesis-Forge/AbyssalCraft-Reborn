package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.equipment.ArmorCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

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

    // Name, durability multiplier, defense of boots, leggings, chestplate and helmet, enchantment value, toughness,
    // knockback resistance and repair item.
    private static final ArmorCompat.Material ABYSSALNITE = ArmorCompat.material("abyssalnite", 35, 3, 6, 8, 3, 13, 1.0F, 0.0F, repair("abyssalnite_ingot"));
    private static final ArmorCompat.Material DREADED_ABYSSALNITE = ArmorCompat.material("dreaded_abyssalnite", 36, 3, 6, 8, 3, 15, 1.0F, 0.0F, repair("dreaded_shard_of_abyssalnite"));
    private static final ArmorCompat.Material REFINED_CORALIUM = ArmorCompat.material("refined_coralium", 37, 3, 6, 8, 3, 14, 1.0F, 0.0F, repair("refined_coralium_ingot"));
    private static final ArmorCompat.Material PLATED_CORALIUM = ArmorCompat.material("plated_coralium", 55, 4, 7, 9, 4, 14, 3.0F, 0.0F, repair("coralium_plate"));
    private static final ArmorCompat.Material DEPTHS = ArmorCompat.material("depths", 33, 3, 6, 8, 3, 25, 1.5F, 0.0F, repair("coralium_gem_cluster_9"));
    private static final ArmorCompat.Material DREADIUM = ArmorCompat.material("dreadium", 40, 3, 6, 8, 3, 15, 1.0F, 0.0F, repair("dreadium_ingot"));
    private static final ArmorCompat.Material DREADIUM_SAMURAI = ArmorCompat.material("dreadium_samurai", 45, 3, 6, 8, 3, 20, 1.5F, 0.0F, repair("dreadium_plate"));
    private static final ArmorCompat.Material ETHAXIUM = ArmorCompat.material("ethaxium", 50, 3, 6, 8, 3, 25, 2.0F, 0.0F, repair("ethaxium_ingot"));

    static {
        registerSet("abyssalnite", ABYSSALNITE);
        registerSet("dreaded_abyssalnite", DREADED_ABYSSALNITE);
        registerSet("refined_coralium", REFINED_CORALIUM);
        registerSet("plated_coralium", PLATED_CORALIUM);
        registerSet("depths", DEPTHS);
        registerSet("dreadium", DREADIUM);
        registerSet("dreadium_samurai", DREADIUM_SAMURAI);
        registerSet("ethaxium", ETHAXIUM);
    }

    /** Register the four armor pieces for one material. */
    private static void registerSet(String prefix, ArmorCompat.Material material) {
        ArmorCompat.Visual visual = prefix.equals("dreadium_samurai") ? ArmorCompat.Visual.DREADIUM_SAMURAI
            : prefix.equals("depths") ? ArmorCompat.Visual.DEPTHS : ArmorCompat.Visual.STANDARD;
        ALL.add(ITEMS.register(prefix + "_helmet", () -> ArmorCompat.piece(material, ArmorItem.Type.HELMET, ItemCompat.properties(), visual)));
        ALL.add(ITEMS.register(prefix + "_chestplate", () -> ArmorCompat.piece(material, ArmorItem.Type.CHESTPLATE, ItemCompat.properties(), visual)));
        ALL.add(ITEMS.register(prefix + "_leggings", () -> ArmorCompat.piece(material, ArmorItem.Type.LEGGINGS, ItemCompat.properties(), visual)));
        ALL.add(ITEMS.register(prefix + "_boots", () -> ArmorCompat.piece(material, ArmorItem.Type.BOOTS, ItemCompat.properties(), visual)));
    }

    /** Lazy repair ingredient resolved by registry id. */
    private static Supplier<Ingredient> repair(String itemId) {
        return () -> Ingredient.of(BuiltInRegistries.ITEM.get(ACRef.id(itemId)));
    }
}
