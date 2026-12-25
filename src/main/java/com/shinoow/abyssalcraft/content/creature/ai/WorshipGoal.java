package com.shinoow.abyssalcraft.content.creature.ai;

import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Now and then a creature walks up to a statue nearby, looks at it for a while and chants. */
public final class WorshipGoal extends Goal {

    private static final int SIGHT = 8;
    private static final double SPEED = 1.2D;

    private final PathfinderMob mob;
    private BlockPos statue;
    private int ticksLeft;

    public WorshipGoal(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.getRandom().nextInt(reducedTickDelay(100)) != 0) return false;
        statue = findStatue();
        return statue != null;
    }

    private BlockPos findStatue() {
        for (BlockPos pos : BlockPos.withinManhattan(mob.blockPosition(), SIGHT, SIGHT, SIGHT)) {
            if (mob.level().getBlockState(pos).is(ShoggothBlocks.WORSHIP_TARGETS)) return pos.immutable();
        }
        return null;
    }

    @Override
    public boolean canContinueToUse() {
        return ticksLeft > 0;
    }

    @Override
    public void start() {
        RandomSource random = mob.getRandom();
        ticksLeft = adjustedTickDelay(20 + random.nextInt(20));
        mob.getNavigation().moveTo(statue.getX() + (random.nextBoolean() ? 1 : -1), statue.getY(),
            statue.getZ() + (random.nextBoolean() ? 1 : -1), SPEED);
        mob.playSound(ModSounds.event("remnant.priest.chant"), 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
    }

    @Override
    public void tick() {
        ticksLeft--;
        mob.getLookControl().setLookAt(statue.getX(), statue.getY(), statue.getZ(), mob.getMaxHeadYRot(), mob.getMaxHeadXRot());
    }
}
