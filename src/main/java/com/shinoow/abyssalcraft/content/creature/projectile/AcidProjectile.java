package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.content.creature.behavior.Acid;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.shoggoth.Shoggoth;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.platform.entity.ACThrowableProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A drop of acid that a shoggoth spits. It flies through other shoggoths. */
public class AcidProjectile extends ACThrowableProjectile {

    private static final float DAMAGE = 6.0F;
    private static final int CORROSION = 8;

    private double splash;

    public AcidProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    /** Lets the drop burst where it lands, and burn everyone so many blocks around. */
    public void splashes(double radius) {
        splash = radius;
    }

    @Override
    protected boolean spares(Entity target) {
        return target instanceof Shoggoth;
    }

    @Override
    protected void trail(double x, double y, double z) {
        level().addParticle(ParticleTypes.ITEM_SLIME, x, y, z, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (splash <= 0.0D || !(getOwner() instanceof Mob owner) || level().isClientSide()) return;
        Blows.cloud(this, ParticleTypes.ITEM_SLIME, result.getLocation(), 24, splash * 0.4D, 0.1D);
        Blows.sound(this, "entity.slime.squish", 1.0F, 0.7F);
        for (LivingEntity victim : Reach.near(owner, result.getLocation(), splash)) burn(victim);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide() && result.getEntity() instanceof LivingEntity victim) burn(victim);
    }

    private void burn(LivingEntity victim) {
        if (!spares(victim)) Acid.burn(victim, ACDamageTypes.projectile(this, ACDamageTypes.ACID), DAMAGE, CORROSION);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        Acid.melt(level(), result.getBlockPos(), getOwner());
    }
}
