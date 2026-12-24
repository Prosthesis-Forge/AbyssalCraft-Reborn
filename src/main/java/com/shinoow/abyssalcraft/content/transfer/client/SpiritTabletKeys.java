package com.shinoow.abyssalcraft.content.transfer.client;

import com.mojang.blaze3d.platform.InputConstants;

import com.shinoow.abyssalcraft.content.transfer.SpiritTabletItem;
import com.shinoow.abyssalcraft.content.transfer.network.SpiritTabletMessage;
import com.shinoow.abyssalcraft.content.transfer.network.SpiritTabletMessage.Action;
import com.shinoow.abyssalcraft.core.client.KeyBindings;
import com.shinoow.abyssalcraft.core.network.ACNetwork;

/** The keys for the spirit tablet. */
public final class SpiritTabletKeys {

    private SpiritTabletKeys() {}

    public static void register() {
        add("spirit_tablet_mode", InputConstants.KEY_V, Action.NEXT_MODE);
        add("spirit_tablet_filter", InputConstants.KEY_B, Action.OPEN_FILTER);
        add("spirit_tablet_path", InputConstants.KEY_G, Action.CLEAR_ROUTE);
    }

    private static void add(String id, int key, Action action) {
        KeyBindings.add(id, key, player -> {
            if (player.isHolding(stack -> stack.getItem() instanceof SpiritTabletItem)) {
                ACNetwork.sendToServer(new SpiritTabletMessage(action));
            }
        });
    }
}
