package com.shinoow.abyssalcraft.content.food;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/** What the creatures leave behind and what is made of it: skins, flesh for rituals, essences and tokens. */
public final class MiscItems {

    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    public static final Supplier<Item> OBLIVION_CATALYST = ITEMS.register("oblivion_catalyst", OblivionCatalystItem::new);
    public static final Supplier<Item> ANTI_BONE = plain("anti_bone");
    public static final Supplier<Item> POWERSTONE_TRACKER =
        ITEMS.register("powerstone_tracker", PowerstoneTrackerItem::new);
    public static final Supplier<Item> EYE_OF_THE_ABYSS =
        ITEMS.register("eye_of_the_abyss", () -> new Item(ItemCompat.properties().stacksTo(1)));
    public static final Supplier<Item> ESSENCE_OF_THE_GATEKEEPER = plain("essence_of_the_gatekeeper");
    public static final Supplier<Item> TOKEN_OF_JZAHAR = plain("token_of_jzahar");
    public static final Supplier<Item> SPIRIT_TABLET_SHARD_0 = plain("spirit_tablet_shard_0");
    public static final Supplier<Item> SPIRIT_TABLET_SHARD_1 = plain("spirit_tablet_shard_1");
    public static final Supplier<Item> SPIRIT_TABLET_SHARD_2 = plain("spirit_tablet_shard_2");
    public static final Supplier<Item> SPIRIT_TABLET_SHARD_3 = plain("spirit_tablet_shard_3");
    public static final Supplier<Item> SKIN_OF_THE_ABYSSAL_WASTELAND = plain("skin_of_the_abyssal_wasteland");
    public static final Supplier<Item> SKIN_OF_THE_DREADLANDS = plain("skin_of_the_dreadlands");
    public static final Supplier<Item> SKIN_OF_OMOTHOL = plain("skin_of_omothol");
    public static final Supplier<Item> OVERWORLD_SHOGGOTH_FLESH = plain("overworld_shoggoth_flesh");
    public static final Supplier<Item> ABYSSAL_SHOGGOTH_FLESH = plain("abyssal_shoggoth_flesh");
    public static final Supplier<Item> DREADED_SHOGGOTH_FLESH = plain("dreaded_shoggoth_flesh");
    public static final Supplier<Item> OMOTHOL_SHOGGOTH_FLESH = plain("omothol_shoggoth_flesh");
    public static final Supplier<Item> SHADOW_SHOGGOTH_FLESH = plain("shadow_shoggoth_flesh");

    private MiscItems() {}

    private static Supplier<Item> plain(String id) {
        return ITEMS.register(id, () -> new Item(ItemCompat.properties()));
    }
}
