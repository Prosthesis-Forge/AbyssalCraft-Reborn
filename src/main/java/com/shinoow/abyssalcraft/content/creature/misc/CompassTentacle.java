package com.shinoow.abyssalcraft.content.creature.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;

/** A tentacle that points to a fixed place in the world for six seconds and vanishes. */
public class CompassTentacle extends ACSimpleEntity implements GeoEntity {

    private static final BlockPos THERE = new BlockPos(4, 54, 85);
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private boolean hasLooked;

    public CompassTentacle(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!hasLooked) {
            lookAtThere();
            hasLooked = true;
        }
        if (tickCount >= 120) {
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            discard();
        }
    }

    private void lookAtThere() {
        double dx = THERE.getX() - getX();
        double dz = THERE.getZ() - getZ();
        setYRot((float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }
}
