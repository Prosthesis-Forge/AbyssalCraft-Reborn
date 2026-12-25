package com.shinoow.abyssalcraft.platform.menu;

//? if >=26.4 {
/*import net.minecraft.world.inventory.Slot;
*///?}

/** What a slot of a menu is for. */
public enum SlotUse {
    INPUT, FUEL, RESULT,
    /** Holds things that nothing happens to. */
    STORAGE,
    INVENTORY, HOTBAR;

    //? if >=26.4 {
    /*Slot.Section section() {
        return switch (this) {
            case INPUT -> Slot.Section.INPUT;
            case FUEL -> Slot.Section.FUEL;
            case RESULT -> Slot.Section.RESULT;
            case STORAGE -> Slot.Section.CONTAINER;
            case INVENTORY -> Slot.Section.INVENTORY;
            case HOTBAR -> Slot.Section.HOTBAR;
        };
    }
    *///?}
}
