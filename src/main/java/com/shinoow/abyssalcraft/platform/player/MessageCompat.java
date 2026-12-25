package com.shinoow.abyssalcraft.platform.player;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Tells a player something. */
public final class MessageCompat {

    private MessageCompat() {}

    /** Shows a line above the hotbar for a moment. */
    public static void statusLine(Player player, Component message) {
        //? if >=26.1 {
        /*player.sendOverlayMessage(message);
        *///?} else {
        player.displayClientMessage(message, true);
        //?}
    }
}
