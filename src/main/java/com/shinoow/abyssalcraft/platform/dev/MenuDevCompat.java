package com.shinoow.abyssalcraft.platform.dev;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.item.ItemStack;

//? if >=26.1 {
/*import net.minecraft.world.inventory.RemoteSlot;
import java.util.List;
*///?}

/** Menus without a player and a connection. */
public final class MenuDevCompat {

    private MenuDevCompat() {}

    /** Carries the numbers of a menu to the menu of a client the way the game does, with 16 bits each. */
    public static void connect(AbstractContainerMenu server, AbstractContainerMenu client) {
        server.setSynchronizer(new Wire(client));
    }

    private record Wire(AbstractContainerMenu receiver) implements ContainerSynchronizer {
        @Override
        public void sendInitialData(AbstractContainerMenu menu, /*? if >=26.1 {*//*List*//*?} else {*/NonNullList/*?}*/<ItemStack> items,
                                    ItemStack carried, int[] data) {
            for (int index = 0; index < data.length; index++) receiver.setData(index, (short) data[index]);
        }

        @Override
        public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {}

        @Override
        public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {}

        @Override
        public void sendDataChange(AbstractContainerMenu menu, int index, int value) {
            receiver.setData(index, (short) value);
        }

        //? if >=26.1 {
        /*@Override
        public RemoteSlot createSlot() {
            return RemoteSlot.PLACEHOLDER;
        }
        *///?}
    }
}
