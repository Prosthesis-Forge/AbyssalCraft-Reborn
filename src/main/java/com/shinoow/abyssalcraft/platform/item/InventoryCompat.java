package com.shinoow.abyssalcraft.platform.item;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

//? if >=26.1 {
/*import net.minecraft.world.entity.EntityEquipment;
*///?}

//? if >=26.4 {
/*import net.minecraft.util.Prediction;
*///?}

/** The inventory of a player, and which slot of the hotbar is in the hand. */
public final class InventoryCompat {

    private InventoryCompat() {}

    /** An inventory of nobody. */
    public static Inventory empty() {
        return new Inventory(null/*? if >=26.1 {*//*, new EntityEquipment()*//*?}*/);
    }

    /** Gives a player an item, which drops if there is no room for it. */
    public static void give(Player player, ItemStack stack) {
        if (!player.addItem(stack)) drop(player, stack);
    }

    /** Drops an item at the feet of a player. */
    public static void drop(Player player, ItemStack stack) {
        player.drop(stack, false/*? if >=26.4 {*//*, Prediction.SERVER_ONLY*//*?}*/);
    }

    public static int selected(Inventory inventory) {
        //? if >=26.1 {
        /*return inventory.getSelectedSlot();
        *///?} else {
        return inventory.selected;
        //?}
    }

    public static void select(Inventory inventory, int slot) {
        //? if >=26.1 {
        /*inventory.setSelectedSlot(slot);
        *///?} else {
        inventory.selected = slot;
        //?}
    }
}
