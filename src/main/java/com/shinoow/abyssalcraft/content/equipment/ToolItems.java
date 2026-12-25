package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.equipment.ToolCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The tools of the five materials, the single weapons and the upgrade kits. */
public final class ToolItems {

    private ToolItems() {}

    /** {@code minecraft:item} registrar in the AbyssalCraft namespace for tools. */
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    /** Every registered tool, in registration order (for datagen / creative fill). */
    public static final List<Supplier<Item>> ALL = new ArrayList<>();

    // The tier below, then harvest level, uses, speed, attack bonus, enchantment value and repair item.
    private static final Tier DARKSTONE = ToolCompat.tier("darkstone", ACRef.vanilla("stone"), 1, 180, 5.0F, 1.0F, 5, repair("darkstone_cobblestone"));
    private static final Tier ABYSSALNITE = ToolCompat.tier("abyssalnite", ACRef.vanilla("netherite"), 4, 1261, 10.0F, 4.0F, 12, repair("abyssalnite_ingot"));
    private static final Tier CORALIUM = ToolCompat.tier("refined_coralium", ACRef.id("abyssalnite"), 5, 1800, 12.0F, 5.0F, 13, repair("refined_coralium_ingot"));
    private static final Tier DREADIUM = ToolCompat.tier("dreadium", ACRef.id("refined_coralium"), 6, 2300, 14.0F, 6.0F, 14, repair("dreadium_ingot"));
    private static final Tier ETHAXIUM = ToolCompat.tier("ethaxium", ACRef.id("dreadium"), 8, 2800, 16.0F, 8.0F, 20, repair("ethaxium_ingot"));
    private static final Tier DREADIUM_KATANA_HILT_TIER = ToolCompat.weaponTier(200, 1.0F, 0, repair("crystal_dreadium"));
    private static final Tier DREADIUM_KATANA_TIER = ToolCompat.weaponTier(1000, 11.0F, 14, repair("crystal_dreadium"));

    static {
        registerTier("darkstone", DARKSTONE);
        registerTier("abyssalnite", ABYSSALNITE);
        registerTier("refined_coralium", CORALIUM);
        registerTier("dreadium", DREADIUM);
        registerTier("ethaxium", ETHAXIUM);
    }

    public static final Supplier<Item> CUDGEL = special("cudgel", () ->
        ToolCompat.cudgel(ItemCompat.properties().durability(1500)));
    public static final Supplier<Item> CORALIUM_LONGBOW = special("coralium_longbow", () ->
        new CoraliumLongbowItem(ItemCompat.properties().durability(637)));
    public static final Supplier<Item> DREADIUM_KATANA_HILT = special("dreadium_katana_hilt", () ->
        ToolCompat.sword(DREADIUM_KATANA_HILT_TIER, 3, -2.4F, ItemCompat.properties()));
    public static final Supplier<Item> DREADIUM_KATANA_BLADE = special("dreadium_katana_blade", () ->
        new Item(ItemCompat.properties()));
    public static final Supplier<Item> DREADIUM_KATANA = special("dreadium_katana", () ->
        ToolCompat.sword(DREADIUM_KATANA_TIER, 3, -2.4F, ItemCompat.properties()));

    static {
        for (UpgradeKit kit : UpgradeKit.values()) {
            special(kit.id(), () -> new Item(ItemCompat.properties().stacksTo(16)));
        }
    }

    /** Register the five standard tools for one tier (vanilla-convention attack/speed modifiers). */
    private static void registerTier(String prefix, Tier tier) {
        ALL.add(ITEMS.register(prefix + "_pickaxe", () -> ToolCompat.pickaxe(tier, 1, -2.8F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_axe", () -> ToolCompat.axe(tier, 6.0F, -3.0F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_shovel", () -> ToolCompat.shovel(tier, 1.5F, -3.0F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_hoe", () -> ToolCompat.hoe(tier, -3, 0.0F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_sword", () -> ToolCompat.sword(tier, 3, -2.4F, ItemCompat.properties())));
    }

    private static Supplier<Item> special(String id, Supplier<Item> factory) {
        Supplier<Item> item = ITEMS.register(id, factory);
        ALL.add(item);
        return item;
    }

    /** Lazy repair ingredient resolved by registry id. */
    static Supplier<Ingredient> repair(String ingotId) {
        return () -> Ingredient.of(BuiltInRegistries.ITEM.get(ACRef.id(ingotId)));
    }
}
