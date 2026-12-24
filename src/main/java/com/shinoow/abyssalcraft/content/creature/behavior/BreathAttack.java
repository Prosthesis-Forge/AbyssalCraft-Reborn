package com.shinoow.abyssalcraft.content.creature.behavior;

import java.util.function.Predicate;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;

/**
 * A breath that hurts the creature its owner looks at, and now and then those close to it. The damage falls with the
 * distance.
 *
 * @param shortest how far the breath reaches at least
 * @param varying  how much farther it can reach
 * @param strength the distance at which it no longer hurts
 * @param damage   the damage for each block that the victim is closer than that
 */
public record BreathAttack(ResourceKey<DamageType> type, double shortest, double varying, float strength, float damage,
                           Predicate<LivingEntity> immune, Effect effect) {

    private static final double SPREAD = 2.0D;

    /** What the breath does to a creature it has hurt. */
    @FunctionalInterface
    public interface Effect {
        void apply(LivingEntity victim, boolean aimedAt);
    }

    public void breathe(Mob owner) {
        LivingEntity target = lookedAt(owner);
        if (target == null) return;
        DamageSource source = ACDamageTypes.source(owner, type);
        for (LivingEntity victim : owner.level().getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(SPREAD), entity -> canHit(owner, entity))) {
            boolean aimedAt = victim == target;
            if (!aimedAt && owner.getRandom().nextInt(3) != 0) continue;
            float amount = (strength - owner.distanceTo(victim)) * damage;
            if (amount > 0.0F && victim.hurt(source, amount)) effect.apply(victim, aimedAt);
        }
    }

    private LivingEntity lookedAt(Mob owner) {
        double reach = shortest + owner.getRandom().nextDouble() * varying;
        Vec3 start = owner.getEyePosition();
        Vec3 end = start.add(owner.getLookAngle().scale(reach));
        HitResult wall = owner.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, owner));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(owner, start, end,
            owner.getBoundingBox().expandTowards(end.subtract(start)).inflate(SPREAD),
            entity -> entity instanceof LivingEntity living && canHit(owner, living), start.distanceToSqr(end));
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    private boolean canHit(Mob owner, LivingEntity entity) {
        return entity != owner && entity.isAlive() && !immune.test(entity);
    }
}
