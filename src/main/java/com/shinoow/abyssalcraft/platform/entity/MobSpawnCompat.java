package com.shinoow.abyssalcraft.platform.entity;

import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

/** Brings creatures into the world the way natural spawning does. */
public final class MobSpawnCompat {

    private MobSpawnCompat() {}

    /** Gives a creature that is about to appear its equipment and variation. */
    public static void finalizeSpawn(ServerLevelAccessor level, Mob mob, MobSpawnType reason) {
        var difficulty = level.getCurrentDifficultyAt(mob.blockPosition());
        //? if <1.21 {
        mob.finalizeSpawn(level, difficulty, reason, null, null);
        //?} else {
        /*mob.finalizeSpawn(level, difficulty, reason, null);
        *///?}
    }

    /** Create and spawn one mob at a viable position within the legacy 16-block disruption radius. */
    public static boolean spawnNear(ServerLevel level, BlockPos origin, EntityType<?> type) {
        return spawnNear(level, origin, type, mob -> {});
    }

    public static boolean spawnNear(ServerLevel level, BlockPos origin, EntityType<?> type, Consumer<Mob> setup) {
        if (!(type.create(level) instanceof Mob mob)) return false;
        BlockPos spawnPos = findSpawnPosition(level, origin);
        mob.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
            level.random.nextFloat() * 360.0F, 0.0F);
        finalizeSpawn(level, mob, MobSpawnType.SPAWNER);
        setup.accept(mob);
        return level.addFreshEntity(mob);
    }

    private static BlockPos findSpawnPosition(ServerLevel level, BlockPos origin) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = origin.getX() + level.random.nextInt(32) - 16;
            int z = origin.getZ() + level.random.nextInt(32) - 16;
            int sampledY = origin.getY() + level.random.nextInt(32) - 16;
            BlockPos sampled = new BlockPos(x, sampledY, z);
            int y = level.canSeeSky(sampled)
                ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)
                : sampledY;
            BlockPos candidate = new BlockPos(x, y, z);
            if (level.isEmptyBlock(candidate) && level.isEmptyBlock(candidate.above())
                && !level.isEmptyBlock(candidate.below())) {
                return candidate;
            }
        }
        return origin.above();
    }
}