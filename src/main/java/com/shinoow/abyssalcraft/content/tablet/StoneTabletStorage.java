package com.shinoow.abyssalcraft.content.tablet;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/** The items and the energy inside a Stone Tablet. */
public final class StoneTabletStorage {

    public static final int INVENTORY_SIZE = 49;
    private static final String INVENTORY = "ItemInventory";
    private static final String ENERGY = "PotEnergy";
    private static final String CURSED = "Cursed";

    private StoneTabletStorage() {}

    public static boolean hasInventory(ItemStack tablet) {
        return ItemDataCompat.read(tablet).has(INVENTORY);
    }

    /** The items inside, or {@code null} if some of them no longer exist: taking the others out would lose them. */
    public static NonNullList<ItemStack> load(ItemStack tablet, HolderLookup.Provider registries) {
        NonNullList<ItemStack> contents = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        DataReader inventory = ItemDataCompat.read(tablet, registries).child(INVENTORY);
        inventory.getItems(contents);
        long readable = contents.stream().filter(stack -> !stack.isEmpty()).count();
        return readable == inventory.itemCount() ? contents : null;
    }

    public static void store(ItemStack tablet, NonNullList<ItemStack> contents, float potentialEnergy,
                             HolderLookup.Provider registries) {
        if (contents.size() != INVENTORY_SIZE) {
            throw new IllegalArgumentException("A Stone Tablet holds exactly " + INVENTORY_SIZE + " slots");
        }
        ItemDataCompat.update(tablet, registries, data -> {
            data.child(INVENTORY).putItems(contents);
            data.putFloat(ENERGY, Math.max(0.0F, potentialEnergy));
        });
    }

    public static void clear(ItemStack tablet) {
        ItemDataCompat.remove(tablet, INVENTORY, ENERGY);
    }

    public static float potentialEnergy(ItemStack tablet) {
        return ItemDataCompat.getFloat(tablet, ENERGY);
    }

    public static int storedStacks(ItemStack tablet) {
        return ItemDataCompat.read(tablet).child(INVENTORY).itemCount();
    }

    public static boolean isCursed(ItemStack tablet) {
        return ItemDataCompat.read(tablet).has(CURSED);
    }

    public static void setCursed(ItemStack tablet, boolean cursed) {
        if (cursed) ItemDataCompat.update(tablet, data -> data.putBoolean(CURSED, true));
        else ItemDataCompat.remove(tablet, CURSED);
    }
}
