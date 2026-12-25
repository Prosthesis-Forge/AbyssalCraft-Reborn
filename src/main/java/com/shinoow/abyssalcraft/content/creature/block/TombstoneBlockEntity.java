package com.shinoow.abyssalcraft.content.creature.block;

import com.shinoow.abyssalcraft.content.creature.ghoul.AbstractGhoul;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Counts down to the next ghoul of a tombstone. */
public final class TombstoneBlockEntity extends BlockEntityCompat implements TickingBlockEntity {

    private int timer;

    public TombstoneBlockEntity(BlockPos pos, BlockState state) {
        super(TombstoneBlocks.BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public void serverTick() {
        if (!(this.level instanceof ServerLevel level) || level.getDifficulty() == Difficulty.PEACEFUL
            || !LevelCompat.canMobsSpawn(level) || LevelCompat.isDay(level)) return;
        if (++timer < ACConfig.tombstoneCooldown.get()) return;
        timer = 0;
        int distance = ACConfig.tombstoneGhoulDistance.get();
        if (level.getEntitiesOfClass(AbstractGhoul.class, new AABB(worldPosition).inflate(distance)).size()
                >= ACConfig.tombstoneMaxSpawn.get()) return;
        Mob ghoul = getBlockState().getBlock() instanceof TombstoneBlock block ? MobSpawnCompat.create(block.ghoul(), level) : null;
        BlockPos spawn = findSpawn(level, worldPosition);
        if (ghoul == null || spawn == null) return;
        ghoul.absMoveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D,
            level.getRandom().nextFloat() * 360.0F, 0.0F);
        MobSpawnCompat.finalizeSpawn(level, ghoul, MobSpawnType.TRIGGERED);
        level.addFreshEntity(ghoul);
    }

    private static BlockPos findSpawn(ServerLevel level, BlockPos pos) {
        for (int radius : new int[]{0, 1, 4}) {
            for (int x = -radius; x <= radius; x += Math.max(1, radius * 2)) {
                for (int z = -radius; z <= radius; z += Math.max(1, radius * 2)) {
                    BlockPos candidate = pos.offset(x, 1, z);
                    if (level.getBlockState(candidate).isAir() && level.getBlockState(candidate.above()).isAir()) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putInt("Timer", timer);
    }

    @Override
    protected void loadData(DataReader in) {
        timer = Math.max(0, in.getInt("Timer"));
    }
}
