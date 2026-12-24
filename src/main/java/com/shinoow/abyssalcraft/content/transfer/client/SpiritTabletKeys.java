package com.shinoow.abyssalcraft.content.transfer.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.content.transfer.SpiritTabletItem;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletStorage;
import com.shinoow.abyssalcraft.content.transfer.network.SpiritTabletMessage;
import com.shinoow.abyssalcraft.core.client.KeyBindings;
import com.shinoow.abyssalcraft.core.network.ACNetwork;

/** The keys for the Spirit Tablet. */
public final class SpiritTabletKeys {

    private static final int MODES = 3;
    private static final int UNCHANGED = -1;

    private SpiritTabletKeys() {}

    public static void register() {
        KeyBindings.add("spirit_tablet_mode", InputConstants.KEY_V, SpiritTabletKeys::nextMode);
        KeyBindings.add("spirit_tablet_filter", InputConstants.KEY_B, player -> send(player, true, false));
        KeyBindings.add("spirit_tablet_path", InputConstants.KEY_G, player -> send(player, false, true));
    }

    private static void nextMode(Player player) {
        int main = nextMode(player.getMainHandItem());
        int off = nextMode(player.getOffhandItem());
        if (main != UNCHANGED || off != UNCHANGED) ACNetwork.sendToServer(new SpiritTabletMessage(main, off, false, false));
    }

    private static int nextMode(ItemStack stack) {
        return stack.getItem() instanceof SpiritTabletItem ? (SpiritTabletStorage.mode(stack) + 1) % MODES : UNCHANGED;
    }

    private static void send(Player player, boolean openFilter, boolean clearPath) {
        if (player.isHolding(stack -> stack.getItem() instanceof SpiritTabletItem)) {
            ACNetwork.sendToServer(new SpiritTabletMessage(UNCHANGED, UNCHANGED, openFilter, clearPath));
        }
    }
}
