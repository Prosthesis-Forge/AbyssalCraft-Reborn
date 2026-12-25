package com.shinoow.abyssalcraft.platform.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

/** A slot that knows its use, which later Minecraft versions tell the narrator and follow with the Tab key. */
public class MenuSlot extends Slot {

    public MenuSlot(SlotUse use, Container container, int index, int x, int y) {
        super(container, index, x, y/*? if >=26.4 {*//*, use.section()*//*?}*/);
    }
}
