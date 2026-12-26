package com.shinoow.abyssalcraft.content.creature.shoggoth;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.Monolith;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

/**
 * Four shoggoths of one size gather, press stones out of their bodies and raise a monolith. The one with this goal leads
 * the others.
 */
final class BuildMonolithGoal extends Goal {

    private static final int HELPERS = 3;
    private static final double EARSHOT = 12.0D;
    private static final double CLOSE = 8.0D;
    /** The shoggoths give up on a site that they have not reached by then. */
    private static final int PATIENCE = 400;
    /** Longer than it takes to press out a stone. */
    private static final int WORK = 100;
    private static final double WALK = 1.1D;
    private static final double RUN = 2.0D;

    private final Shoggoth leader;
    private List<Shoggoth> helpers = List.of();
    @Nullable
    private BlockPos site;
    private BlockPos meeting;
    private int nextCall;
    private boolean pressing;
    private boolean built;

    BuildMonolithGoal(Shoggoth leader) {
        this.leader = leader;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!leader.wantsMonolith()) return false;
        List<Shoggoth> free = leader.level().getEntitiesOfClass(Shoggoth.class, leader.getBoundingBox().inflate(EARSHOT),
            other -> other != leader && other.getType() == leader.getType() && other.isFree());
        site = free.size() < HELPERS ? null : findSite();
        if (site == null) {
            leader.postponeMonolith();
            return false;
        }
        helpers = List.copyOf(free.subList(0, HELPERS));
        return true;
    }

    @Override
    public void start() {
        meeting = besides(site, 3);
        nextCall = 0;
        pressing = false;
        built = false;
        leader.build(PATIENCE);
        for (Shoggoth helper : helpers) {
            helper.postponeMonolith();
            helper.build(PATIENCE);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return site != null && leader.isBuilding() && leader.getTarget() == null
            && helpers.stream().allMatch(LivingEntity::isAlive);
    }

    /** Otherwise the first stroll would end the work. */
    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void tick() {
        if (pressing) {
            raise();
        } else if (leader.position().closerThan(Vec3.atBottomCenterOf(site), CLOSE)
            && helpers.stream().allMatch(helper -> helper.closerThan(leader, CLOSE))) {
            pressing = true;
            press(leader);
            helpers.forEach(this::press);
        } else if (--nextCall <= 0) {
            nextCall = adjustedTickDelay(20);
            leader.getNavigation().moveTo(meeting.getX(), meeting.getY(), meeting.getZ(), WALK);
            for (Shoggoth helper : helpers) helper.getNavigation().moveTo(leader, WALK);
        }
    }

    @Override
    public void stop() {
        leader.build(0);
        helpers.forEach(helper -> helper.build(0));
        helpers = List.of();
        site = null;
    }

    private void press(Shoggoth shoggoth) {
        if (shoggoth.getTarget() != null) return;
        shoggoth.build(WORK);
        shoggoth.pressStone(site);
    }

    /** The monolith stands as soon as the stones are out. The shoggoths go away when they can walk again. */
    private void raise() {
        if (!built && leader.hasPressedStone()) {
            Monolith.place((ServerLevel) leader.level(), site, leader.getRandom(), BaseBlocks.MONOLITH_STONE.get().defaultBlockState());
            leader.hasMonolith();
            built = true;
        }
        if (leader.isAtStone()) return;
        if (built) stepBack();
        site = null;
    }

    private void stepBack() {
        for (Shoggoth shoggoth : leader.level().getEntitiesOfClass(Shoggoth.class, new AABB(site).inflate(5.0D))) {
            BlockPos away = besides(site, 7);
            shoggoth.getNavigation().moveTo(away.getX(), shoggoth.getY(), away.getZ(), RUN);
        }
    }

    private BlockPos besides(BlockPos pos, int distance) {
        RandomSource random = leader.getRandom();
        return pos.offset(random.nextBoolean() ? distance : -distance, 0, random.nextBoolean() ? distance : -distance);
    }

    /** A free place on firm ground nearby, or the ooze next to it. */
    @Nullable
    private BlockPos findSite() {
        Level level = leader.level();
        RandomSource random = leader.getRandom();
        for (int attempt = 0; attempt < 10; attempt++) {
            BlockPos pos = leader.blockPosition().offset(random.nextInt(20) - 10, random.nextInt(6) - 3, random.nextInt(20) - 10);
            BlockState ground = level.getBlockState(pos.below());
            if (!level.isEmptyBlock(pos.above()) || !level.getBlockState(pos).canBeReplaced()
                || ground.is(BaseBlocks.MONOLITH_STONE.get()) || ground.is(ShoggothBlocks.SHOGGOTH_BIOMASS.get())
                || !ground.isFaceSturdy(level, pos.below(), Direction.UP)) continue;
            for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (isOoze(level, near)) return isOoze(level, near.below()) ? near.below() : near.immutable();
            }
            return pos;
        }
        return null;
    }

    private static boolean isOoze(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(ShoggothBlocks.SHOGGOTH_OOZE.get());
    }
}
