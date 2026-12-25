package com.shinoow.abyssalcraft.platform.item;

import net.minecraft.world.entity.player.Inventory;

//? if >=26.1 {
/*import net.minecraft.world.entity.EntityEquipment;
*///?}

/** The inventory of a player, and which slot of the hotbar is in the hand. */
public final class InventoryCompat {

    private InventoryCompat() {}

    /** An inventory of nobody. */
    public static Inventory empty() {
        return new Inventory(null/*? if >=26.1 {*//*, new EntityEquipment()*//*?}*/);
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
