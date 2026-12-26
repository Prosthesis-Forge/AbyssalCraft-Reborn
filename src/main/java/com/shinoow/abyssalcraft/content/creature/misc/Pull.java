package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * How a black hole and an implosion drag everybody towards them but the eldritch. One can walk away from both, and
 * whoever crouches beside a wall holds on to it.
 */
final class Pull {

    /** What is left of the pull for those who hold on, who stand behind a wall, and who are in the air. */
    private static final double HOLDING_ON = 0.15D;
    private static final double SHELTERED = 0.3D;
    /** The air slows nobody down, so that the same pull would carry them five times as far as over the ground. */
    private static final double FLYING = 0.3D;
    private static final double LIFT = 0.5D;

    private Pull() {}

    static List<LivingEntity> victims(Entity center, double range) {
        return center.level().getEntitiesOfClass(LivingEntity.class, center.getBoundingBox().inflate(range),
            victim -> victim.isAlive() && !victim.isSpectator() && !CreatureKinds.isEldritch(victim)
                && distance(center, victim) <= range);
    }

    static double distance(Entity center, Entity victim) {
        return middle(center).distanceTo(middle(victim));
    }

    private static Vec3 middle(Entity entity) {
        return entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
    }

    /**
     * Drags everybody a little in this tick. Has to run on both sides, for players move themselves.
     *
     * @param strength the speed that somebody near the center gains, in blocks per tick; a player on the ground can walk
     *                 against 0.09 and run against 0.12
     */
    static void drag(Entity center, double range, double strength) {
        for (LivingEntity victim : victims(center, range)) {
            if (victim instanceof Player player ? !player.level().isClientSide() || player.getAbilities().flying
                : victim.level().isClientSide()) continue;
            double speed = strength * (1.0D - distance(center, victim) / range);
            if (holdsOn(victim)) speed *= HOLDING_ON;
            else if (isSheltered(center, victim)) speed *= SHELTERED;
            if (!victim.onGround()) speed *= FLYING;
            Vec3 way = middle(center).subtract(middle(victim)).normalize().scale(speed);
            victim.push(way.x, way.y * LIFT, way.z);
        }
    }

    private static boolean holdsOn(LivingEntity victim) {
        AABB arms = victim.getBoundingBox().inflate(0.25D, -0.2D, 0.25D);
        return victim.isShiftKeyDown() && !victim.level().noCollision(victim, arms);
    }

    /** Whether there is a wall between the two. */
    static boolean isSheltered(Entity center, LivingEntity victim) {
        return center.level().clip(new ClipContext(middle(center), victim.getEyePosition(), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, center)).getType() != HitResult.Type.MISS;
    }
}
