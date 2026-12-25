package com.shinoow.abyssalcraft.content.ritual.network;

import com.shinoow.abyssalcraft.content.ritual.item.GatekeeperStaffItem;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import com.shinoow.abyssalcraft.platform.player.MessageCompat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Client &rarr; server: switch the Staff of the Gatekeeper in the sender's hands between portals and attacks.
 * The packet carries no client-selected state.
 */
public class StaffModeMessage implements NetworkChannel.ACPacket {

    public StaffModeMessage() {}

    public StaffModeMessage(FriendlyByteBuf buf) {}

    @Override
    public void write(FriendlyByteBuf buf) {}

    @Override
    public void handle(NetworkChannel.Context ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        boolean changed = toggle(player.getMainHandItem(), player);
        if (!changed) toggle(player.getOffhandItem(), player);
    }

    private static boolean toggle(ItemStack stack, ServerPlayer player) {
        if (!(stack.getItem() instanceof GatekeeperStaffItem staff)) return false;
        MessageCompat.statusLine(player, staff.changeMode(stack));
        return true;
    }
}
