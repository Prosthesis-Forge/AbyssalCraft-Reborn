package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.equipment.ToolCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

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

    // The material below, then harvest level, uses, speed, attack bonus and enchantment value.
    private static final ToolCompat.Material DARKSTONE = ToolCompat.tools("darkstone", ACRef.vanilla("stone"), 1, 180, 5.0F, 1.0F, 5);
    private static final ToolCompat.Material ABYSSALNITE = ToolCompat.tools("abyssalnite", ACRef.vanilla("netherite"), 4, 1261, 10.0F, 4.0F, 12);
    private static final ToolCompat.Material CORALIUM = ToolCompat.tools("refined_coralium", ACRef.id("abyssalnite"), 5, 1800, 12.0F, 5.0F, 13);
    private static final ToolCompat.Material DREADIUM = ToolCompat.tools("dreadium", ACRef.id("refined_coralium"), 6, 2300, 14.0F, 6.0F, 14);
    private static final ToolCompat.Material ETHAXIUM = ToolCompat.tools("ethaxium", ACRef.id("dreadium"), 8, 2800, 16.0F, 8.0F, 20);
    private static final ToolCompat.Material CUDGEL_MATERIAL = ToolCompat.weapon("cudgel", 1500, 0.0F, 0);
    private static final ToolCompat.Material KATANA_HILT_MATERIAL = ToolCompat.weapon("dreadium_katana", 200, 1.0F, 0);
    private static final ToolCompat.Material KATANA_MATERIAL = ToolCompat.weapon("dreadium_katana", 1000, 11.0F, 14);

    static {
        registerSet("darkstone", DARKSTONE);
        registerSet("abyssalnite", ABYSSALNITE);
        registerSet("refined_coralium", CORALIUM);
        registerSet("dreadium", DREADIUM);
        registerSet("ethaxium", ETHAXIUM);
    }

    public static final Supplier<Item> CUDGEL = special("cudgel", () ->
        ToolCompat.sword(CUDGEL_MATERIAL, 19, -2.4F, ItemCompat.properties()));
    public static final Supplier<Item> CORALIUM_LONGBOW = special("coralium_longbow", () ->
        new CoraliumLongbowItem(ItemCompat.properties().durability(637)));
    public static final Supplier<Item> DREADIUM_KATANA_HILT = special("dreadium_katana_hilt", () ->
        ToolCompat.sword(KATANA_HILT_MATERIAL, 3, -2.4F, ItemCompat.properties()));
    public static final Supplier<Item> DREADIUM_KATANA_BLADE = special("dreadium_katana_blade", () ->
        new Item(ItemCompat.properties()));
    public static final Supplier<Item> DREADIUM_KATANA = special("dreadium_katana", () ->
        ToolCompat.sword(KATANA_MATERIAL, 3, -2.4F, ItemCompat.properties()));

    static {
        for (UpgradeKit kit : UpgradeKit.values()) {
            special(kit.id(), () -> new Item(ItemCompat.properties().stacksTo(16)));
        }
    }

    private static void registerSet(String prefix, ToolCompat.Material material) {
        ALL.add(ITEMS.register(prefix + "_pickaxe", () -> ToolCompat.pickaxe(material, 1, -2.8F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_axe", () -> ToolCompat.axe(material, 6.0F, -3.0F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_shovel", () -> ToolCompat.shovel(material, 1.5F, -3.0F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_hoe", () -> ToolCompat.hoe(material, -3, 0.0F, ItemCompat.properties())));
        ALL.add(ITEMS.register(prefix + "_sword", () -> ToolCompat.sword(material, 3, -2.4F, ItemCompat.properties())));
    }

    private static Supplier<Item> special(String id, Supplier<Item> factory) {
        Supplier<Item> item = ITEMS.register(id, factory);
        ALL.add(item);
        return item;
    }
}
