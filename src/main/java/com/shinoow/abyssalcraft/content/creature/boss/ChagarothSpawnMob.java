package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

/**
 * A spawn of Cha'garoth: a piece of a rib cage that runs on its ribs. It hunts in packs, waits under ceilings for somebody
 * to walk below, and closes its ribs around the back of a player, who drags it along until something hurts it.
 */
public final class ChagarothSpawnMob extends DreadMinion {

    private static final String CLING = "attack.cling";
    private static final String DROP = "attack.drop";
    private static final String SPRING = "misc.spring";
    private static final String HANG = "misc.hang";

    private static final EntityDataAccessor<Boolean> CLIMBING =
        SynchedEntityData.defineId(ChagarothSpawnMob.class, EntityDataSerializers.BOOLEAN);
    /** The id of the player on whose back it is, or 0. */
    private static final EntityDataAccessor<Integer> HOST = SynchedEntityData.defineId(ChagarothSpawnMob.class, EntityDataSerializers.INT);

    /** How far from its prey another one of the pack still joins in. */
    private static final double PACK = 12.0D;

    private static final int MOST_ON_ONE = 3;
    private static final double WEIGHT = 0.15D;
    private static final int CLINGING_TICKS = 160;
    /** How often it bites whom it clings to, in the middle of each time, as its animation does. */
    private static final int BITING = 20;
    private static final float BITE = 1.0F;
    private static final int PAUSE = 120;
    /** How many degrees it crawls around its host in a tick, and how far apart several of them sit. */
    private static final float CRAWLING = 8.0F;
    private static final int APART = 50;

    private static final int LOWEST_CEILING = 3;
    private static final int HIGHEST_CEILING = 8;
    /** It drops on whoever is that close to the place below it. */
    private static final double BELOW = 2.5D;
    /** When it sees somebody who does not come closer for so long, it climbs down. */
    private static final int PATIENCE = 160;
    private static final int DROP_OMEN = 12;
    private static final double DROP_SPEED = 0.3D;
    private static final double FASTEST_ASIDE = 0.5D;
    private static final double LANDING = 1.2D;

    /** How much of the way it turns to a wall in a tick. */
    private static final float TILTING = 0.25F;

    @Nullable
    private LivingEntity host;
    /** In which direction it looks while it crawls around its host. */
    private float side;
    private int clingsAgainAt;
    private int hangsAgainAt = 100;
    private int waiting;
    private boolean bitten;
    @Nullable
    private Omen omen;
    private float tilted;
    private float tiltedBefore;

    public ChagarothSpawnMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.CHAGAROTH_SPAWN);
        moves().add("attack.bite").lasts(8, 2, 10).reach(1.0D).turning(25.0F, 0.0F)
            .hits(() -> {
                Blows.sound(this, "entity.evoker_fangs.attack", 0.5F, 1.7F);
                Blows.strikeTarget(this, 1.5D, 1.0F);
            });
        moves().add("attack.pounce").lasts(10, 14, 8).cooldown(80).reach(1.5D, 6.0D).turning(25.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.silverfish.ambient", 1.0F, 0.6F);
            })
            .acting(this::pounce);
        moves().add(CLING).lastsUntilStopped().windingUp(this::cling).onEnd(this::letGo);
        moves().add(SPRING).lasts(8, 20, 4).onCommand()
            .acting(tick -> {
                if (tick == 0) Blows.sound(this, "entity.slime.jump_small", 0.8F, 1.2F);
                rise(0.45D);
                if (verticalCollision && !onGround()) moves().start(HANG);
            });
        moves().add(HANG).lastsUntilStopped().windingUp(this::hang)
            .onEnd(() -> hangsAgainAt = tickCount + 200 + getRandom().nextInt(200));
        moves().add(DROP).lasts(DROP_OMEN, 24, 8).onCommand().turning(20.0F, 0.0F)
            .onStart(this::aim)
            .breaksAt(0.5F, () -> {})
            .windingUp(tick -> rise(0.1D))
            .acting(this::drop)
            .onEnd(() -> {
                if (omen != null) omen.discard();
                omen = null;
            });
        moves().add(RestGoal.RISE).lasts(18, 0, 0).onCommand();
    }

    /** It holds on to what is above it, and does not move otherwise. */
    private void rise(double up) {
        setDeltaMovement(0.0D, up, 0.0D);
    }

    // Clinging

    /** Throws itself at the target and clings to it, or bites it if it cannot do that. */
    private void pounce(int tick) {
        LivingEntity target = getTarget();
        if (target == null) return;
        if (tick == 0) {
            bitten = false;
            Blows.sound(this, "entity.slime.jump_small", 1.0F, 1.1F);
            Body.leap(this, target.position(), 0.42D, 0.9D);
        }
        if (tick >= 2 && !bitten && Reach.gap(this, target) <= 0.4D) land(target);
    }

    private void land(LivingEntity victim) {
        bitten = true;
        Blows.sound(this, "entity.evoker_fangs.attack", 0.6F, 1.6F);
        boolean clings = victim instanceof Player && tickCount >= clingsAgainAt && !victim.isInWater() && countOn(victim) < MOST_ON_ONE;
        if (!Blows.strike(this, victim, clings ? 0.5F : 1.0F) || !clings || !victim.isAlive()) return;
        host = victim;
        entityData.set(HOST, victim.getId());
        AttributeCompat.setBonus(victim.getAttribute(Attributes.MOVEMENT_SPEED), burden(), -WEIGHT, true);
        moves().start(CLING);
    }

    private long countOn(LivingEntity victim) {
        return pack(4.0D).stream().filter(other -> other.host == victim).count();
    }

    private List<ChagarothSpawnMob> pack(double range) {
        return level().getEntitiesOfClass(ChagarothSpawnMob.class, getBoundingBox().inflate(range), other -> other != this && other.isAlive());
    }

    private void cling(int tick) {
        if (host == null || !host.isAlive() || host.isRemoved() || host.level() != level() || host.isInWater() || !canAttack(host)
            || tick >= CLINGING_TICKS) {
            moves().stop();
        } else if (tick % BITING == BITING / 2) {
            Blows.sound(this, "entity.evoker_fangs.attack", 0.3F, 1.9F);
            // Damage that nobody causes, because a blow would push its host away each time.
            if (!EffectHooks.isDreadImmune(host)) DamageCompat.hurt(host, ACDamageTypes.source(level(), ACDamageTypes.DREAD), BITE);
            Infection.dread(host);
        }
    }

    /** Takes its weight off its host, whatever happens to either of them, and falls off. */
    private void letGo() {
        if (host == null) return;
        LivingEntity left = host;
        host = null;
        entityData.set(HOST, 0);
        AttributeCompat.setBonus(left.getAttribute(Attributes.MOVEMENT_SPEED), burden(), 0.0D, false);
        clingsAgainAt = tickCount + PAUSE;
        if (isRemoved()) return;
        // The back of its host may have been in a wall.
        if (!level().noCollision(this)) setPos(left.position());
        Vec3 back = Body.facing(this).scale(-0.3D);
        EntityCompat.push(this, back.x, 0.25D, back.z);
    }

    /** The world lets go of an entity with the empty callback, also when it only unloads the place. */
    @Override
    public void setLevelCallback(EntityInLevelCallback callback) {
        super.setLevelCallback(callback);
        if (callback == EntityInLevelCallback.NULL) letGo();
    }

    /** Several can hang on one victim, and each of them weighs on it. */
    private ResourceLocation burden() {
        return ACRef.id("spawn_of_chagaroth_" + getId());
    }

    /** Both sides put it on its host, so that it does not lag behind. It crawls to the back from where it has landed. */
    private void ride() {
        int id = entityData.get(HOST);
        if (id == 0 || !(level().getEntity(id) instanceof LivingEntity carrier)) {
            side = getYRot();
            return;
        }
        side = Mth.approachDegrees(side, carrier.yBodyRot + (getId() % MOST_ON_ONE - 1) * APART, CRAWLING);
        Vec3 way = Vec3.directionFromRotation(0.0F, side).scale(-carrier.getBbWidth() / 2.0D - 0.15D);
        setPos(carrier.getX() + way.x, carrier.getY(0.45D), carrier.getZ() + way.z);
        setDeltaMovement(Vec3.ZERO);
        setYRot(side);
        setYBodyRot(side);
        setYHeadRot(side);
    }

    public boolean isClinging() {
        return entityData.get(HOST) != 0;
    }

    // Hanging under ceilings

    private void lookForCeiling() {
        if (tickCount < hangsAgainAt || getTarget() != null || !onGround() || isInWater() || isPassenger() || moves().current() != null
            || getRandom().nextInt(40) != 0 || !hasCeiling()) return;
        moves().start(SPRING);
    }

    private boolean hasCeiling() {
        BlockPos.MutableBlockPos pos = blockPosition().mutable();
        for (int height = 1; height <= HIGHEST_CEILING; height++) {
            pos.move(Direction.UP);
            BlockState block = level().getBlockState(pos);
            if (!block.getCollisionShape(level(), pos).isEmpty()) {
                return height >= LOWEST_CEILING && block.isFaceSturdy(level(), pos, Direction.DOWN);
            }
        }
        return false;
    }

    private void hang(int tick) {
        LivingEntity prey = getTarget();
        if (tick == 0) waiting = 0;
        rise(0.1D);
        if (tick > 2 && !verticalCollision || prey != null && ++waiting > PATIENCE) {
            moves().stop();
        } else if (prey != null && prey.getY() < getY() && position().subtract(prey.position()).horizontalDistance() <= BELOW && hasLineOfSight(prey)) {
            moves().start(DROP);
        }
    }

    /** Marks where it will come down, which is where its prey stands now. */
    private void aim() {
        LivingEntity prey = getTarget();
        Blows.sound(this, "entity.silverfish.hurt", 1.2F, 0.5F);
        if (prey == null) return;
        Vec3 ground = Reach.onGround(level(), prey.position());
        omen = Omen.mark((ServerLevel) level(), ground, LANDING, DROP_OMEN + fallingTicks(getY() - ground.y), SIGN);
    }

    /** How long it falls, from its speed at the start and what it gains in each tick. */
    private static int fallingTicks(double height) {
        return Mth.ceil((Math.sqrt(DROP_SPEED * DROP_SPEED + 0.16D * Math.max(height, 0.0D)) - DROP_SPEED) / 0.08D);
    }

    private void drop(int tick) {
        if (tick == 0) {
            bitten = false;
            Vec3 way = omen == null ? Vec3.ZERO : omen.position().subtract(position());
            Vec3 speed = way.multiply(1.0D, 0.0D, 1.0D).scale(1.0D / Math.max(fallingTicks(-way.y), 1));
            if (speed.length() > FASTEST_ASIDE) speed = speed.normalize().scale(FASTEST_ASIDE);
            EntityCompat.push(this, speed.x, -DROP_SPEED, speed.z);
            return;
        }
        LivingEntity target = getTarget();
        if (!bitten && target != null && Reach.gap(this, target) <= 0.3D) {
            land(target);
        } else if (onGround()) {
            Blows.crumbs(this, position(), 12);
            Blows.sound(this, "entity.slime.squish_small", 1.0F, 0.7F);
            if (!bitten) Blows.strikeAll(this, Reach.near(this, position(), LANDING), 0.8F);
            moves().stop();
        }
    }

    @Override
    protected void registerAttack() {
        super.registerAttack();
        goalSelector.addGoal(0, new HoldGoal());
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(CLIMBING, false);
        data.define(HOST, 0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public boolean onClimbable() {
        return entityData.get(CLIMBING);
    }

    @Override
    public void tick() {
        super.tick();
        ride();
        if (level().isClientSide()) {
            tiltedBefore = tilted;
            tilted = Mth.clamp(tilted + (onClimbable() ? TILTING : -TILTING), 0.0F, 1.0F);
        } else {
            entityData.set(CLIMBING, horizontalCollision && moves().current() == null);
        }
    }

    /** How far it has turned to the wall that it climbs, from 0 to 1. Only a client knows. */
    public float tilted(float partialTick) {
        return Mth.lerp(partialTick, tiltedBefore, tilted);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        // It lands on its feet from any height.
        fallDistance = 0.0F;
        lookForCeiling();
        LivingEntity target = getTarget();
        if (target == null || tickCount % 20 != 0) return;
        for (ChagarothSpawnMob other : pack(PACK)) if (other.getTarget() == null && other.canAttack(target)) other.setTarget(target);
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt && (moves().is(CLING) || moves().is(HANG))) moves().stop();
        return hurt;
    }

    @Override
    public boolean isPushable() {
        return super.isPushable() && !isClinging();
    }

    @Override
    protected void doPush(Entity other) {
        if (!isClinging()) super.doPush(other);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        // It waits in silence.
        return moves().is(HANG) ? null : ModSounds.event("dreadspawn.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("dreadspawn.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("dreadspawn.death");
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.4F;
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SILVERFISH_STEP;
    }

    /** Keeps it from walking while it holds on to something. */
    private final class HoldGoal extends Goal {

        private HoldGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return moves().is(CLING) || moves().is(HANG);
        }

        @Override
        public void start() {
            getNavigation().stop();
        }
    }
}
