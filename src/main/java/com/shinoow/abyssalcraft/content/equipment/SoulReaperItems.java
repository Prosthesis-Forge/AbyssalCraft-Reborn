package com.shinoow.abyssalcraft.content.equipment;

import java.util.function.Supplier;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.equipment.ToolCompat;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

public final class SoulReaperItems {

    private SoulReaperItems() {}

    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    public static final Supplier<Item> SOUL_REAPER_BLADE = ITEMS.register("soulreaper", () ->
        ToolCompat.soulReaper(new Item.Properties()));
}
