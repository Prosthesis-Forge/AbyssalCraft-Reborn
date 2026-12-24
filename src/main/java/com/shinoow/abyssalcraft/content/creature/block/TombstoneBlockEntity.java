package com.shinoow.abyssalcraft.content.creature.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.config.ContentConfigMatrix;
import com.shinoow.abyssalcraft.content.creature.ghoul.AbstractGhoul;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;

/** Counts down to the next ghoul of a tombstone. */
public final class TombstoneBlockEntity extends BlockEntityCompat {

    private int timer;

    public TombstoneBlockEntity(BlockPos pos, BlockState state) {
        super(TombstoneBlocks.BLOCK_ENTITY.get(), pos, state);
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state,
                                  TombstoneBlockEntity tombstone) {
        if (level.getDifficulty() == Difficulty.PEACEFUL
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || level.isDay()) return;
        if (++tombstone.timer < ContentConfigMatrix.tombstoneCooldown()) return;
        tombstone.timer = 0;
        int distance = ContentConfigMatrix.tombstoneGhoulDistance();
        if (level.getEntitiesOfClass(AbstractGhoul.class, new AABB(pos).inflate(distance)).size()
                >= ContentConfigMatrix.tombstoneMaxSpawn()) return;
        Mob ghoul = state.getBlock() instanceof TombstoneBlock block ? block.ghoul().create(level) : null;
        BlockPos spawn = findSpawn(level, pos);
        if (ghoul == null || spawn == null) return;
        ghoul.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D,
            level.random.nextFloat() * 360.0F, 0.0F);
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