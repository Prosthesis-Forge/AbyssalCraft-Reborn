package com.shinoow.abyssalcraft.content.creature;


import com.shinoow.abyssalcraft.core.world.ACBiomes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;

/** Shared Purged-biome checks for effect and interaction hooks. */
public final class PurgeHooks {

    private PurgeHooks() {}

    public static boolean isPurged(LivingEntity entity) {
        return isPurged(entity.level(), entity.blockPosition());
    }

    public static boolean isPurged(LevelAccessor level, BlockPos pos) {
        return level.getBiome(pos).is(ACBiomes.PURGED);
    }
}