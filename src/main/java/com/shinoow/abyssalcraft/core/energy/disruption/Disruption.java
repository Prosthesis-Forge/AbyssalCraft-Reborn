package com.shinoow.abyssalcraft.core.energy.disruption;

import com.shinoow.abyssalcraft.core.energy.DeityType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Something bad that happens when energy is drawn without a Place of Power.
 *
 * @param deity the only one whose statues cause it, or null if all of them do
 */
public record Disruption(String name, @Nullable DeityType deity, Deed deed) {

    /** What happens at a place. The players are those within 16 blocks. */
    public interface Deed {
        void happen(ServerLevel level, BlockPos pos, List<? extends Player> players);
    }

    public static Component displayName(String name) {
        return Component.translatable("ac.disruption." + name);
    }
}
