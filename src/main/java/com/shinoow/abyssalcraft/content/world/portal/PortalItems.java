package com.shinoow.abyssalcraft.content.world.portal;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/** The gateway keys. */
public final class PortalItems {

    private PortalItems() {}

    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    public static final Supplier<GatewayKeyItem> GATEWAY_KEY = key("gatewaykey", 0);
    public static final Supplier<GatewayKeyItem> DREADLANDS_GATEWAY_KEY = key("gatewaykeydl", 1);
    public static final Supplier<GatewayKeyItem> OMOTHOL_GATEWAY_KEY = key("gatewaykeyjzh", 2);
    public static final Supplier<GatewayKeyItem> SILVER_KEY = key("silver_key", 3);
    public static final Supplier<Item> DREAD_PLAGUED_GATEWAY_KEY = ITEMS.register("dreadkey", () ->
        new Item(ItemCompat.properties()));

    private static Supplier<GatewayKeyItem> key(String id, int tier) {
        return ITEMS.register(id, () -> new GatewayKeyItem(tier));
    }
}
