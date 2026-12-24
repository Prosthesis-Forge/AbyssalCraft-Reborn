package com.shinoow.abyssalcraft.content.transfer.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.content.transfer.SpiritTabletItem;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletStorage;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;

/** Client to server: does something with the spirit tablet that the player holds. */
public record SpiritTabletMessage(Action action) implements NetworkChannel.ACPacket {

    public enum Action { NEXT_MODE, OPEN_FILTER, CLEAR_ROUTE }

    public SpiritTabletMessage(FriendlyByteBuf buf) {
        this(buf.readEnum(Action.class));
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(action);
    }

    @Override
    public void handle(NetworkChannel.Context ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack tablet = player.getItemInHand(hand);
            if (!(tablet.getItem() instanceof SpiritTabletItem)) continue;
            switch (action) {
                case NEXT_MODE -> SpiritTabletStorage.nextMode(tablet);
                case OPEN_FILTER -> SpiritTabletItem.openMenu(player, hand, tablet);
                case CLEAR_ROUTE -> SpiritTabletStorage.clearRoute(tablet);
            }
            return;
        }
    }
}
