package com.shinoow.abyssalcraft.content.creature.base;

import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Performer;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A hostile creature with a GeckoLib model. One that fights with moves describes them in its constructor, calls
 * {@link Fighting#begin} in {@link #registerAttack} and {@code CreatureAnimations.performer} in
 * {@link #registerControllers}.
 */
public abstract class ModeledMob extends ACMob implements GeoEntity, Performer {

    private static final EntityDataAccessor<Integer> MOVE =
        SynchedEntityData.defineId(ModeledMob.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private final Moves moves = new Moves(this, MOVE);

    protected ModeledMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(MOVE, 0);
    }

    @Override
    public final Moves moves() {
        return moves;
    }

    @Override
    public void aiStep() {
        moves.tick();
        super.aiStep();
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        float before = getHealth();
        boolean hurt = super.takeDamage(source, amount);
        if (hurt) moves.hurt(before - getHealth());
        return hurt;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return Fighting.bodyControl(this);
    }

    /** Most models are posed by their look and play no animations. */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public final AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }
}
