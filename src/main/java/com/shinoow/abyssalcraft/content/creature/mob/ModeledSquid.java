package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Performer;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.SquidCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A squid with a GeckoLib model that fights with moves. It steers itself in place of the squid of the game: it swims a
 * course and faces where it wants to, forwards or backwards, in water and in liquid coralium, and never leaves them.
 */
public abstract class ModeledSquid extends SquidCompat implements GeoEntity, Performer {

    private static final EntityDataAccessor<Integer> MOVE =
        SynchedEntityData.defineId(ModeledSquid.class, EntityDataSerializers.INT);

    /** How quickly it takes up a new course. */
    private static final double THRUST = 0.15D;
    /** How far ahead of its middle it looks for the shore. */
    private static final double FEELING = 0.9D;
    private static final float STEEPEST = 60.0F;

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private final Moves moves = new Moves(this, MOVE);
    /** Where it swims, in blocks per tick. */
    protected Vec3 course = Vec3.ZERO;
    private float health;

    protected ModeledSquid(EntityType<? extends Squid> type, Level level) {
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

    /** Runs in every tick on the server. */
    protected abstract void serverStep();

    /** It has lost health. */
    protected abstract void onHurt(float amount);

    /** What it faces now. The length does not matter, and without one it keeps its direction. */
    protected abstract Vec3 gaze();

    /** How many degrees it turns in a tick. */
    protected abstract float agility();

    /** Whether it is in a liquid in which it can live. */
    public final boolean isAtHome() {
        return isInWater() || PoolGoal.isIn(this);
    }

    @Override
    public void aiStep() {
        moves.tick();
        Vec3 speed = getDeltaMovement();
        float yaw = getYRot();
        float pitch = getXRot();
        super.aiStep();
        // The squid of the game has changed its speed and direction by now.
        if (level().isClientSide()) {
            setYRot(getYHeadRot());
            yBodyRot = getYHeadRot();
            return;
        }
        if (isAtHome()) setDeltaMovement(within(speed.lerp(course, THRUST)));
        face(yaw, pitch);
        float lost = health - getHealth();
        health = getHealth();
        if (lost > 0.0F) {
            moves.hurt(lost);
            onHurt(lost);
        }
        serverStep();
    }

    private void face(float yaw, float pitch) {
        Vec3 gaze = gaze();
        double level = gaze.horizontalDistance();
        if (level > 0.01D) {
            float most = agility();
            yaw = turned(yaw, (float) (Mth.atan2(gaze.z, gaze.x) * Mth.RAD_TO_DEG) - 90.0F, most);
            float slope = (float) (-Mth.atan2(gaze.y, level) * Mth.RAD_TO_DEG);
            pitch = turned(pitch, Mth.clamp(slope, -STEEPEST, STEEPEST), most);
        }
        setYRot(yaw);
        setYHeadRot(yaw);
        yBodyRot = yaw;
        setXRot(pitch);
    }

    private static float turned(float angle, float wanted, float most) {
        return angle + Mth.clamp(Mth.wrapDegrees(wanted - angle), -most, most);
    }

    /** Takes from a speed what would carry the squid out of the liquid. */
    private Vec3 within(Vec3 speed) {
        Vec3 middle = getBoundingBox().getCenter();
        double x = isLiquid(middle.add(Math.signum(speed.x) * FEELING, 0.0D, 0.0D)) ? speed.x : 0.0D;
        double z = isLiquid(middle.add(0.0D, 0.0D, Math.signum(speed.z) * FEELING)) ? speed.z : 0.0D;
        double y = isLiquid(new Vec3(middle.x, getBoundingBox().maxY + 0.1D, middle.z)) ? speed.y : Math.min(speed.y, -0.02D);
        return new Vec3(x, y, z);
    }

    private boolean isLiquid(Vec3 place) {
        FluidState fluid = level().getFluidState(BlockPos.containing(place));
        return fluid.is(FluidTags.WATER) || ModFluids.CORALIUM.is(fluid.getType());
    }

    /** The game counts steps only for creatures that it moves itself. */
    @Override
    public void travel(Vec3 way) {
        super.travel(way);
        calculateEntityAnimation(true);
    }

    /** It breathes liquid coralium, too. */
    @Override
    protected void handleAirSupply(int air) {
        if (PoolGoal.isIn(this)) setAirSupply(getMaxAirSupply());
        else super.handleAirSupply(air);
    }

    /** Its body has the direction of its head already. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {}
        };
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves.cue());
    }

    @Override
    public final AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }
}
