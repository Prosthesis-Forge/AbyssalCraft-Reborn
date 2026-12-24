package com.shinoow.abyssalcraft.core.energy.network;

import com.shinoow.abyssalcraft.core.energy.client.EnergyEffects;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import com.shinoow.abyssalcraft.platform.Platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** Tells a player which disruption has happened, and where. */
public record DisruptionMessage(String name, BlockPos pos) implements NetworkChannel.ACPacket {

    public DisruptionMessage(FriendlyByteBuf buf) {
        this(buf.readUtf(), buf.readBlockPos());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(name);
        buf.writeBlockPos(pos);
    }

    @Override
    public void handle(NetworkChannel.Context ctx) {
        if (Platform.isPhysicalClient()) {
            EnergyEffects.disruption(name, pos);
        }
    }
}
