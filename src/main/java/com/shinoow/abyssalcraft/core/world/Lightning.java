package com.shinoow.abyssalcraft.core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

public final class Lightning {

    private Lightning() {}

    /** @param harmless whether it is only to be seen and heard */
    public static void strike(ServerLevel level, BlockPos pos, boolean harmless) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        bolt.moveTo(Vec3.atBottomCenterOf(pos));
        bolt.setVisualOnly(harmless);
        level.addFreshEntity(bolt);
    }
}
