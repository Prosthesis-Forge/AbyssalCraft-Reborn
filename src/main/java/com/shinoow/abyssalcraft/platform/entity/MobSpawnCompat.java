package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/** Brings creatures into the world the way natural spawning does. */
public final class MobSpawnCompat {

    private MobSpawnCompat() {}

    /** A new entity, which is not yet in the level. */
    @Nullable
    public static <T extends Entity> T create(EntityType<T> type, Level level) {
        //? if >=26.1 {
        /*return type.create(level, EntitySpawnReason.MOB_SUMMONED);
        *///?} else {
        return type.create(level);
        //?}
    }

    /** Gives a creature that is about to appear its equipment and variation. */
    public static void finalizeSpawn(ServerLevelAccessor level, Mob mob, MobSpawnType reason) {
        var difficulty = level.getCurrentDifficultyAt(mob.blockPosition());
        //? if <1.21 {
        mob.finalizeSpawn(level, difficulty, reason, null, null);
        //?} else {
        /*mob.finalizeSpawn(level, difficulty, reason, null);
        *///?}
    }

    /** Lets a new creature take the place, the age and the name of another one, which stays for now. */
    @Nullable
    public static <T extends Mob> T spawnInPlaceOf(ServerLevel level, LivingEntity other, EntityType<T> type) {
        T mob = MobSpawnCompat.create(type, level);
        if (mob == null) return null;
        mob.absMoveTo(other.getX(), other.getY(), other.getZ(), other.getYRot(), other.getXRot());
        finalizeSpawn(level, mob, MobSpawnType.CONVERSION);
        mob.setBaby(other.isBaby());
        if (other.hasCustomName()) mob.setCustomName(other.getCustomName());
        if (other instanceof Player || other instanceof Mob old && old.isPersistenceRequired()) mob.setPersistenceRequired();
        return level.addFreshEntity(mob) ? mob : null;
    }

    /** Takes a dying entity out of the world as soon as the game has dropped its loot. */
    public static void vanish(ServerLevel level, Entity entity) {
        level.getServer()./*? if >=26.1 {*//*schedule*//*?} else {*/tell/*?}*/(new TickTask(level.getServer().getTickCount(), entity::discard));
    }

    /** Spawns a creature at a free place at most 16 blocks away. */
    public static boolean spawnNear(ServerLevel level, BlockPos origin, EntityType<?> type) {
        return spawnNear(level, origin, type, mob -> {});
    }

    public static boolean spawnNear(ServerLevel level, BlockPos origin, EntityType<?> type, Consumer<Mob> setup) {
        if (!(MobSpawnCompat.create(type, level) instanceof Mob mob)) return false;
        BlockPos spawnPos = findSpawnPosition(level, origin);
        mob.absMoveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
            level.getRandom().nextFloat() * 360.0F, 0.0F);
        finalizeSpawn(level, mob, MobSpawnType.SPAWNER);
        setup.accept(mob);
        return level.addFreshEntity(mob);
    }

    private static BlockPos findSpawnPosition(ServerLevel level, BlockPos origin) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = origin.getX() + level.getRandom().nextInt(32) - 16;
            int z = origin.getZ() + level.getRandom().nextInt(32) - 16;
            int sampledY = origin.getY() + level.getRandom().nextInt(32) - 16;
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
