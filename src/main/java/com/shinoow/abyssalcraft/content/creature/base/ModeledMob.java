package com.shinoow.abyssalcraft.content.creature.base;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A hostile creature with a GeckoLib model. */
public abstract class ModeledMob extends ACMob implements GeoEntity {

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    protected ModeledMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    /** Most models are posed by their look and play no animations. */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public final AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }
}
