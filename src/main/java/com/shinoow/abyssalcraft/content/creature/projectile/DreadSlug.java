package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.ACThrowableProjectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A slug of dread that wounds and infects. It flies through those whom the dread plague cannot harm. */
public class DreadSlug extends ACThrowableProjectile {

    /** For so many ticks it passes through everything, so that it first leaves the body of its owner. */
    private int harmlessTicks = 5;
    private double splash;

    public DreadSlug(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean spares(Entity target) {
        return target instanceof LivingEntity living && EffectHooks.isDreadImmune(living);
    }

    /** Lets it hit also what is right before the mouth that has spat it. */
    public void hitAtOnce() {
        harmlessTicks = 0;
    }

    /** Lets it burst where it lands, and hurt everyone so many blocks around. */
    public void splashes(double radius) {
        splash = radius;
    }

    @Override
    protected void onHit(HitResult result) {
        if (tickCount <= harmlessTicks) return;
        super.onHit(result);
        if (splash <= 0.0D || !(getOwner() instanceof Mob owner) || level().isClientSide()) return;
        Blows.shards(this, "minecraft:nether_wart_block", result.getLocation(), 24, splash * 0.4D);
        Blows.sound(this, "entity.slime.squish", 1.0F, 0.7F);
        for (LivingEntity victim : Reach.near(owner, result.getLocation(), splash)) {
            if (!spares(victim)) wound(victim);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide() && result.getEntity() instanceof LivingEntity victim) wound(victim);
    }

    private void wound(LivingEntity victim) {
        Infection.dread(victim);
        victim.hurt(damageSources().thrown(this, getOwner()), 6.0F);
    }
}
