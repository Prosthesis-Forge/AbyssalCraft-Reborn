package com.shinoow.abyssalcraft.content.material;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.item.CraftingToolItem;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.List;
import java.util.function.Supplier;

public final class MachineContentItems {

    private MachineContentItems() {}

    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final Supplier<Item> TRANSMUTATION_GEM =
        ITEMS.register("transmutation_gem", () -> new CraftingToolItem(ItemCompat.properties().durability(10).rarity(Rarity.RARE)));
    public static final List<Supplier<Item>> ALL = List.of(TRANSMUTATION_GEM);
}
