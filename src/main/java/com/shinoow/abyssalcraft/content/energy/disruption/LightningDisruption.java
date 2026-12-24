package com.shinoow.abyssalcraft.content.energy.disruption;

import java.util.List;

import com.shinoow.abyssalcraft.core.energy.DeityType;

import com.shinoow.abyssalcraft.core.energy.disruption.Disruption;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Strikes lightning at the source of the energy. */
public final class LightningDisruption extends Disruption {

    public LightningDisruption(String name, DeityType deity) {
        super(name, deity);
    }

    @Override
    public void disrupt(Level level, BlockPos pos, List<Player> players) {
        if (level.isClientSide()) {
            return;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(Vec3.atBottomCenterOf(pos));
            level.addFreshEntity(bolt);
        }
    }
}
