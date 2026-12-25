package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.player.MessageCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Tells a player who clicks on a block how much energy it holds. */
final class EnergyStatus {

    private EnergyStatus() {}

    static InteractionResult show(Level level, Player player, IEnergyContainer block) {
        if (!level.isClientSide()) {
            MessageCompat.statusLine(player, Component.translatable("message.abyssalcraft.energy.status",
                (int) block.getContainedEnergy(), block.getMaxEnergy()));
        }
        return InteractionCompat.success(level);
    }
}
