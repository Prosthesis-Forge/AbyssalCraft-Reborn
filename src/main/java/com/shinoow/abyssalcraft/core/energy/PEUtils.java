package com.shinoow.abyssalcraft.core.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.shinoow.abyssalcraft.core.energy.network.PEStreamMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;

/** Moves energy between blocks and items. What does not fit stays where it was. */
public final class PEUtils {

    private static final double STREAM_VIEW = 30.0D;

    private PEUtils() {}

    /** Moves at most {@code amount} from one block to another, and returns how much it was. */
    public static float transfer(IEnergyContainer from, IEnergyContainer to, float amount) {
        if (!from.canTransferPE() || !to.canAcceptPE()) return 0.0F;
        float pulled = from.consumeEnergy(amount);
        float left = to.addEnergy(pulled);
        from.addEnergy(left);
        return pulled - left;
    }

    /** Moves at most {@code amount} from an item into a block, and returns how much it was. */
    public static float transferFromItem(ItemStack stack, IEnergyContainer to, float amount) {
        if (!(stack.getItem() instanceof IEnergyContainerItem item) || !item.canTransferPE(stack) || !to.canAcceptPE()) {
            return 0.0F;
        }
        float pulled = item.consumeEnergy(stack, amount);
        float left = to.addEnergy(pulled);
        item.addEnergy(stack, left);
        return pulled - left;
    }

    /** Moves at most {@code amount} from a block into an item, and returns how much it was. */
    public static float transferToItem(IEnergyContainer from, ItemStack stack, float amount) {
        if (!(stack.getItem() instanceof IEnergyContainerItem item) || !from.canTransferPE() || !item.canAcceptPE(stack)) {
            return 0.0F;
        }
        float pulled = from.consumeEnergy(amount);
        float left = item.addEnergy(stack, pulled);
        from.addEnergy(left);
        return pulled - left;
    }

    /** Shows a stream of energy to the players within thirty blocks. */
    public static void broadcastPEStream(Level level, BlockPos origin, BlockPos target) {
        if (!(level instanceof ServerLevel server)) return;
        for (ServerPlayer player : server.players()) {
            if (player.position().closerThan(Vec3.atCenterOf(origin), STREAM_VIEW)) {
                ACNetwork.sendToPlayer(player, new PEStreamMessage(origin, target));
            }
        }
    }
}
