package com.shinoow.abyssalcraft.content.machine;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The engravings, which the engraver stamps coins with, and the coins that they make. */
public final class Engravings {

    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    /** What a coin can show: the elder sign, or one of the deities. */
    public static final List<String> DESIGNS = List.of("elder", "cthulhu", "hastur", "jzahar", "azathoth",
        "nyarlathotep", "yog_sothoth", "shub_niggurath");

    /** Every engraving and then every stamped coin, in the order of the creative tab. */
    public static final List<Supplier<Item>> ALL = new ArrayList<>();

    private static final int BLANK_USES = 50;
    private static final int USES = 10;

    static {
        engraving("blank_engraving", BLANK_USES);
        for (String design : DESIGNS) engraving(engraving(design), USES);
        for (String design : DESIGNS) ALL.add(ITEMS.register(coin(design), () -> new Item(ItemCompat.properties())));
    }

    private Engravings() {}

    public static String engraving(String design) {
        return design + "_engraving";
    }

    public static String coin(String design) {
        return design + "_coin";
    }

    private static void engraving(String id, int uses) {
        ALL.add(ITEMS.register(id, () -> new Item(ItemCompat.properties().durability(uses))));
    }
}
