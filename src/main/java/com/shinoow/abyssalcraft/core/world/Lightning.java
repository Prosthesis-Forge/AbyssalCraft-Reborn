package com.shinoow.abyssalcraft.core.world;

import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

public final class Lightning {

    private Lightning() {}

    /** @param harmless whether it is only to be seen and heard */
    public static void strike(ServerLevel level, BlockPos pos, boolean harmless) {
        LightningBolt bolt = MobSpawnCompat.create(EntityType.LIGHTNING_BOLT, level);
        bolt.setPos(Vec3.atBottomCenterOf(pos));
        bolt.setVisualOnly(harmless);
        level.addFreshEntity(bolt);
    }
}
