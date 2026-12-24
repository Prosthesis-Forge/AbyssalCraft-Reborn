package com.shinoow.abyssalcraft.content.energy.disruption;

import java.util.List;
import java.util.function.BiConsumer;

import com.shinoow.abyssalcraft.core.energy.DeityType;

import com.shinoow.abyssalcraft.core.energy.disruption.Disruption;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A disruption that does something to every player in reach. */
public final class PlayerDisruption extends Disruption {

    private final BiConsumer<Player, Level> action;

    public PlayerDisruption(String name, DeityType deity, BiConsumer<Player, Level> action) {
        super(name, deity);
        this.action = action;
    }

    @Override
    public void disrupt(Level level, BlockPos pos, List<Player> players) {
        if (level.isClientSide()) {
            return;
        }
        for (Player player : players) {
            action.accept(player, level);
        }
    }
}
