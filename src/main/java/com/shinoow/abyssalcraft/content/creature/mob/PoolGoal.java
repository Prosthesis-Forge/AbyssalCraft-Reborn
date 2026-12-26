package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/** Sends a creature that has nothing to do into a pool of liquid coralium nearby. */
final class PoolGoal extends Goal {

    private static final int RANGE = 12;
    private static final int DEPTH = 4;
    private static final int LOOKS = 16;
    private static final int INTERVAL = 100;

    private final PathfinderMob creature;
    private BlockPos pool;

    PoolGoal(PathfinderMob creature) {
        this.creature = creature;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    /** Whether an entity has its feet in liquid coralium. */
    static boolean isIn(Entity entity) {
        return isPool(entity.level(), entity.blockPosition());
    }

    private static boolean isPool(Level level, BlockPos pos) {
        return ModFluids.CORALIUM.is(level.getFluidState(pos).getType());
    }

    @Override
    public boolean canUse() {
        // Asked every other tick.
        if ((creature.tickCount + creature.getId()) % INTERVAL > 1 || creature.getTarget() != null || isIn(creature)) return false;
        pool = find();
        return pool != null;
    }

    /** The ground of a pool, found by looking at a few places around. */
    private BlockPos find() {
        Level level = creature.level();
        for (int look = 0; look < LOOKS; look++) {
            BlockPos pos = creature.blockPosition().offset(creature.getRandom().nextInt(2 * RANGE + 1) - RANGE,
                creature.getRandom().nextInt(DEPTH + 2) - DEPTH, creature.getRandom().nextInt(2 * RANGE + 1) - RANGE);
            if (!isPool(level, pos)) continue;
            for (int depth = 0; depth < DEPTH && isPool(level, pos.below()); depth++) pos = pos.below();
            return pos;
        }
        return null;
    }

    @Override
    public void start() {
        creature.getNavigation().moveTo(pool.getX() + 0.5D, pool.getY(), pool.getZ() + 0.5D, 1.0D);
    }

    @Override
    public boolean canContinueToUse() {
        return creature.getTarget() == null && creature.getNavigation().isInProgress();
    }

    @Override
    public void stop() {
        creature.getNavigation().stop();
    }
}
