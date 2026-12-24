package com.shinoow.abyssalcraft.core.energy.network;

import com.shinoow.abyssalcraft.core.energy.client.EnergyEffects;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import com.shinoow.abyssalcraft.platform.Platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** Server to client: draw a stream of energy between two positions. */
public class PEStreamMessage implements NetworkChannel.ACPacket {

    private final BlockPos posFrom;
    private final BlockPos posTo;

    public PEStreamMessage(BlockPos posFrom, BlockPos posTo) {
        this.posFrom = posFrom;
        this.posTo = posTo;
    }

    public PEStreamMessage(FriendlyByteBuf buf) {
        this.posFrom = buf.readBlockPos();
        this.posTo = buf.readBlockPos();
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(posFrom);
        buf.writeBlockPos(posTo);
    }

    @Override
    public void handle(NetworkChannel.Context ctx) {
        if (Platform.isPhysicalClient()) {
            EnergyEffects.peStream(posFrom, posTo);
        }
    }
}
