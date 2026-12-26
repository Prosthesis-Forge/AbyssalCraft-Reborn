package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.misc.CoralGrowth;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

import javax.annotation.Nullable;
import java.util.Set;

/**
 * Asorah, the fallen dragon. The coral has eaten her and does not let her die. First she fights from the air
 * ({@link DragonFlying}), then she comes down again and again ({@link DragonOnFoot}), and at last the coral tears her
 * wings and she stays on the ground. The ghosts of her kin keep her alive, see {@link DragonLinks}.
 */
public final class DragonBoss extends BossMob implements EntityPartCompat.Parent, Dragon {

    public static final String PHASE_TWO = "misc.phase_two";
    public static final String PHASE_THREE = "misc.phase_three";
    static final String FALL = "misc.fall";
    static final String STUNNED = "misc.stunned";

    private static final EntityDataAccessor<Boolean> GROUNDED =
        SynchedEntityData.defineId(DragonBoss.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TORN =
        SynchedEntityData.defineId(DragonBoss.class, EntityDataSerializers.BOOLEAN);

    private static final CreatureAnimations.Cue HOVERS = new CreatureAnimations.Cue("misc.idle", true, -1);
    private static final CreatureAnimations.Cue STANDS = new CreatureAnimations.Cue("misc.stand", true, -2);
    private static final CreatureAnimations.Cue WALKS = new CreatureAnimations.Cue("move.walk", true, -3);

    /** What stops her and who bumps into her. The box of her type is as large as her wings, so that the game draws them. */
    private static final EntityDimensions TRUNK = EntityDimensions.scalable(8.0F, 5.0F);
    private static final double SIGHT = 64.0D;
    private static final double WAKING = 24.0D;
    private static final int CALM = 60;

    /** The ticks that one beat of the wings takes in the flight animation. */
    private static final int WINGBEAT = 36;
    /** How much of a blow gets through her scales, and how much while the coral changes her. */
    private static final float SCALES = 0.25F;
    private static final float CHANGING = 0.1F;
    private static final float SCORCH = 0.7F;
    private static final int LONGEST_FALL = 80;

    /** The ticks of the change to the last phase in which her wings burst and in which she is on the ground. */
    private static final int BURST = 24;
    private static final int BURST_DOWN = 38;
    private static final double BURST_HEIGHT = 8.0D;

    /** The ticks of her death: she lies on the ground, the coral grows over her, and it crumbles. */
    private static final int DEATH_DOWN = 40;
    private static final int DEATH_GROWS = 72;
    private static final int DEATH_CRUMBLES = 130;
    private static final double DEATH_REARS = 4.0D;

    private final DragonBody body = new DragonBody(this);
    private final DragonFlightController flight = new DragonFlightController(this);
    private final Omens omens = new Omens(this, CoralGrowth.COLOR);
    private final DragonFlying air = new DragonFlying(this, flight, omens);
    private final DragonOnFoot foot = new DragonOnFoot(this, flight, omens);
    private final DragonLinks links = new DragonLinks(this);
    private int restedAt;
    /** A new phase that waits until she has got up. */
    private boolean changes;
    /** Where the present fall has begun. */
    private Vec3 fallsFrom = Vec3.ZERO;

    public DragonBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.DRAGON_BOSS);
        setNoGravity(true);
        air.learn(moves());
        foot.learn(moves());
        moves().add(PHASE_TWO).lasts(14, 36, 12).turning(0.0F, 0.0F).onCommand().onStart(this::rise).windingUp(tick -> {
            if (tick == 8) Blows.sound(this, "entity.ender_dragon.growl", 8.0F, 0.6F);
        }).hits(() -> links.call(2));
        moves().add(PHASE_THREE).lasts(BURST, 46, 14).turning(0.0F, 0.0F).onCommand().windingUp(this::suffer).acting(this::tear);
        moves().add(FALL).lastsUntilStopped();
        moves().add(STUNNED).lasts(8, 78, 20).turning(0.0F, 0.0F).onCommand();
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(20, 30, 20).turning(0.0F, 0.0F).onCommand().windingUp(tick -> {
            if (tick == 12) Blows.sound(this, "entity.ender_dragon.growl", 5.0F, 0.55F);
        }).acting(tick -> {
            if (tick == 18) Blows.sound(this, "entity.ravager.roar", 6.0F, 0.5F);
        });
        if (!level.isClientSide()) refreshDimensions();
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(GROUNDED, false);
        data.define(TORN, false);
    }

    @Override
    protected void registerGoals() {
        Fighting.stand(this, goalSelector);
        goalSelector.addGoal(3, new RestGoal<>(this, WAKING, CALM, () -> isGrounded() && flight.fromHome() < 6.0D));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new Watch(this));
    }

    /** Attacks players who come near to the place where she lives. She sees them from high above. */
    private static final class Watch extends NearestAttackableTargetGoal<Player> {

        private final DragonBoss dragon;

        private Watch(DragonBoss dragon) {
            super(dragon, Player.class, true);
            this.dragon = dragon;
        }

        @Override
        protected double getFollowDistance() {
            return SIGHT;
        }

        @Override
        public boolean canUse() {
            return super.canUse() && dragon.flight.guards(target);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.FLIES, true, this::cue);
    }

    @Nullable
    private CreatureAnimations.Cue cue() {
        if (!isAlive()) return null;
        CreatureAnimations.Cue cue = moves().cue();
        if (cue != null) return cue;
        if (isGrounded()) return body.isWalking() ? WALKS : STANDS;
        return body.isHovering() ? HOVERS : null;
    }

    // ---------------------------------------------------------------- her body

    @Override
    public float pastYaw(int ticks, float partialTick) {
        return body.pastYaw(ticks, partialTick) + 180.0F;
    }

    @Override
    public double pastY(int ticks, float partialTick) {
        return body.pastY(ticks, partialTick);
    }

    /** How steeply her body rises, in degrees. */
    public float pitch(float partialTick) {
        return body.pitch(partialTick);
    }

    /** Whether her wings are torn. */
    public boolean isTorn() {
        return entityData.get(TORN);
    }

    public boolean isGrounded() {
        return entityData.get(GROUNDED);
    }

    /** The room that her body takes up. */
    AABB trunk() {
        return body.trunk().getBoundingBox();
    }

    /** For how many ticks her breath has come out of her mouth, or -1 if it does not. */
    public float breathes(float partialTick) {
        float time = moves().time(partialTick);
        if (moves().is(DragonFlying.STRAFE)) return DragonFlying.breath(time);
        return moves().is(DragonOnFoot.BREATH) ? DragonOnFoot.breath(time) : -1.0F;
    }

    /** For how many ticks her breath goes on. */
    public float breathesOn(float partialTick) {
        return (moves().is(DragonFlying.STRAFE) ? DragonFlying.STRAFE_TICKS : DragonOnFoot.BREATH_TICKS) - breathes(partialTick);
    }

    /** Whether the light gathers in her, before she breathes or calls the crystals. */
    public boolean drawsBreath() {
        float time = moves().time(0.0F);
        if (moves().is(DragonFlying.STRAFE)) return time >= 14.0F && time < DragonFlying.STRAFE_WINDUP;
        if (moves().is(DragonOnFoot.BREATH)) return time >= 8.0F && time < DragonOnFoot.BREATH_WINDUP;
        return moves().is(DragonOnFoot.CRYSTALS) && time >= 6.0F && time < 30.0F;
    }

    /** Whether she lies flat on the ground. */
    boolean isLying() {
        return moves().is(STUNNED) || moves().is(RestGoal.REST);
    }

    @Override
    protected boolean isFlyingGiant() {
        return true;
    }

    @Override
    @Nullable
    protected EntityDimensions bodySize() {
        return level().isClientSide() ? null : TRUNK;
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public EntityPartCompat.Part<?>[] getParts() {
        return body.parts();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    /** Her claws and her wings do that, but not her box. */
    @Override
    protected void pushEntities() {}

    @Override
    public boolean onClimbable() {
        return false;
    }

    /** No block stops her on the ways that {@link DragonFlightController} has calculated. */
    @Override
    public void travel(Vec3 input) {
        noPhysics = true;
        super.travel(input);
        noPhysics = false;
    }

    // ---------------------------------------------------------------- the fight

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            if (isAlive()) steer();
            else setDeltaMovement(Vec3.ZERO);
        }
        body.tick();
        if (level().isClientSide() && isAlive()) show();
    }

    private void show() {
        if (!isGrounded() && moves().current() == null && tickCount % WINGBEAT == 0) {
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, getSoundSource(), 5.0F,
                0.7F + random.nextFloat() * 0.2F, false);
        }
        if (!ACConfig.particleEntity.get() || tickCount % 2 != 0) return;
        Entity trunk = body.trunk();
        level().addParticle(ParticleTypes.GLOW, trunk.getRandomX(0.6D), trunk.getRandomY(), trunk.getRandomZ(0.6D),
            0.0D, 0.0D, 0.0D);
    }

    private void steer() {
        Move move = moves().current();
        int tick = (int) moves().time(0.0F) + 1;
        if (move == null) {
            if (isGrounded()) foot.wander();
            else air.cruise();
        } else if (moves().is(FALL)) {
            if (flight.fall() || tick > LONGEST_FALL) hitGround();
        } else if (moves().is(PHASE_THREE) && !isGrounded()) {
            flyTorn(tick);
        } else if (isGrounded()) {
            foot.step(tick);
        } else {
            air.fly(tick);
        }
        flight.go();
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        flight.home();
        LivingEntity target = getTarget();
        if (target != null && tickCount % 20 == 0 && !flight.guards(target)) setTarget(null);
        boolean helpless = moves().is(FALL) || moves().is(STUNNED);
        if (links.tick() && !helpless && !isChanging()) {
            Blows.sound(this, "entity.ender_dragon.hurt", 8.0F, 0.6F);
            Blows.sound(this, "block.glass.break", 6.0F, 0.5F);
            moves().start(isGrounded() ? STUNNED : FALL);
        } else if (changes && !helpless) {
            changes = false;
            links.cut();
            moves().start(phase() == 2 ? PHASE_TWO : PHASE_THREE);
        } else if (moves().current() == null && links.mayCall()) {
            Blows.sound(this, "entity.ender_dragon.growl", 8.0F, 0.6F);
            links.call(phase() == 2 ? 1 : 2);
        }
    }

    @Override
    protected void beginPhase(int phase) {
        changes = true;
    }

    private boolean isChanging() {
        return changes || moves().is(PHASE_TWO) || moves().is(PHASE_THREE);
    }

    /** She has fallen out of the sky and lies there. */
    private void hitGround() {
        crash(position(), 6.0D);
        settle();
        moves().start(STUNNED);
    }

    /** She stands on the ground from now on. */
    void settle() {
        if (isGrounded()) return;
        entityData.set(GROUNDED, true);
        foot.begin();
    }

    /** She is in the air from now on. */
    void rise() {
        entityData.set(GROUNDED, false);
        air.begin();
    }

    /** Whether she can make a heavy move again. */
    boolean isRested() {
        return tickCount >= restedAt;
    }

    /** She has made a heavy move, and waits so many ticks before the next one. */
    void tire(int ticks) {
        restedAt = tickCount + ticks;
    }

    // ---------------------------------------------------------------- the last change

    private void suffer(int tick) {
        if (tick == 0) rise();
        if (tick % 6 == 2) Blows.sound(this, "block.amethyst_cluster.break", 5.0F, 0.4F + tick * 0.02F);
        if (tick == 6) Blows.sound(this, "entity.ender_dragon.hurt", 8.0F, 0.7F);
        fallsFrom = position();
    }

    /** The coral bursts out of her wings, she comes down, and when she is up again she cries. */
    private void tear(int tick) {
        if (tick == 0) {
            entityData.set(TORN, true);
            Blows.sound(this, "entity.generic.explode", 6.0F, 0.6F);
            Blows.sound(this, "block.glass.break", 8.0F, 0.4F);
            Vec3 aside = Body.facing(this).yRot(Mth.HALF_PI).scale(6.0D);
            for (int side = -1; side <= 1; side += 2) {
                Blows.shards(this, "minecraft:prismarine", position().add(aside.scale(side)).add(0.0D, 4.0D, 0.0D), 60, 2.0D);
            }
        } else if (tick == BURST_DOWN - BURST) {
            crash(position(), 6.0D);
            for (LivingEntity victim : Reach.near(this, position(), 6.0D)) Body.knock(victim, position(), 1.0D, 0.4D);
            settle();
        } else if (tick == 34) {
            Blows.sound(this, "entity.ravager.roar", 8.0F, 0.4F);
            Blows.sound(this, "entity.ender_dragon.growl", 8.0F, 0.5F);
        }
    }

    private void flyTorn(int tick) {
        if (tick <= BURST) {
            flight.hover(BURST_HEIGHT, null, 0.0F);
            return;
        }
        double way = Mth.clamp((double) (tick - BURST) / (BURST_DOWN - BURST), 0.0D, 1.0D);
        double ground = flight.floor(getX(), getZ());
        flight.touchDown(new Vec3(getX(), Mth.lerp(way * way, fallsFrom.y, ground), getZ()));
    }

    // ---------------------------------------------------------------- blows

    /** Whoever carries the coral belongs to her. */
    @Override
    public boolean canAttack(LivingEntity target) {
        return !CreatureKinds.is(target, CreatureKinds.CORALIUM_CARRIERS) && super.canAttack(target);
    }

    /** Strikes with a share of her strength, and in hardcore mode with the coral besides. */
    boolean strike(LivingEntity victim, float share) {
        if (!Blows.strike(this, victim, share)) return false;
        if (ACConfig.hardcoreMode.get() && victim instanceof Player) {
            DamageCompat.endCooldown(victim);
            DamageCompat.hurt(victim, ACDamageTypes.source(this, ACDamageTypes.CORALIUM),
                Math.max(1.0F, ACConfig.damageAmpl.get().floatValue()));
        }
        return true;
    }

    /** Burns with her breath whoever is at a place, but nobody twice. */
    void scorch(Vec3 place, double radius, Set<LivingEntity> struck) {
        for (LivingEntity victim : Reach.near(this, place, radius)) scorch(victim, struck);
    }

    void scorch(LivingEntity victim, Set<LivingEntity> struck) {
        if (struck.add(victim) && strike(victim, SCORCH)) Infection.byCarrierOfCoralium(victim);
    }

    /** The ground breaks under her. */
    void crash(Vec3 place, double radius) {
        Blows.sound(this, "entity.generic.explode", 4.0F, 0.6F);
        Blows.sound(this, "entity.ravager.step", 6.0F, 0.4F);
        for (double ring = 2.0D; ring <= radius; ring += 2.0D) Blows.crack(this, place, ring);
    }

    boolean isTiedTo(DragonMinion minion) {
        return links.contains(minion);
    }

    /** Only players and explosions get through her scales. Her head has none, and when she lies there she has no strength. */
    @Override
    public boolean hurtPart(EntityPartCompat.Part<?> part, DamageSource source, float amount) {
        if (!(source.getEntity() instanceof Player) && !source.is(DamageTypes.EXPLOSION)
                && !source.is(DamageTypes.PLAYER_EXPLOSION)) return false;
        if (!body.isHead(part) && !moves().is(STUNNED)) amount = amount * SCALES + 1.0F;
        return super.takeBlow(source, isChanging() && !moves().is(STUNNED) ? amount * CHANGING : amount);
    }

    @Override
    protected boolean takeBlow(DamageSource source, float amount) {
        return false;
    }

    // ---------------------------------------------------------------- coming and going

    /** She gets up out of the ground when somebody calls her. */
    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        settle();
        moves().start(RestGoal.RISE);
    }

    @Override
    protected void tickACDeath(int deathTick) {
        if (deathTick == 1) {
            links.cut();
            level().levelEvent(null, 1018, blockPosition(), 0);
        }
        if (deathTick == 1 || fallsFrom == Vec3.ZERO) fallsFrom = position();
        if (deathTick <= DEATH_DOWN) {
            // From the ground she rears up once more.
            double way = (double) deathTick / DEATH_DOWN;
            double height = Mth.lerp(way * way, fallsFrom.y, flight.floor(getX(), getZ()));
            setPos(getX(), height + Math.sin(Math.PI * way) * DEATH_REARS, getZ());
            if (deathTick == DEATH_DOWN) crash(position(), 8.0D);
        } else if (deathTick >= DEATH_GROWS && deathTick < DEATH_CRUMBLES) {
            float pitch = 0.4F + (deathTick - DEATH_GROWS) * 0.01F;
            if (deathTick % 7 == 0) Blows.sound(this, "block.amethyst_cluster.place", 4.0F, pitch);
        } else if (deathTick >= DEATH_CRUMBLES && deathTick % 5 == 0) {
            Blows.sound(this, "block.amethyst_block.break", 4.0F, 0.5F);
            Vec3 place = position().add((random.nextDouble() - 0.5D) * 12.0D, 1.5D, (random.nextDouble() - 0.5D) * 12.0D);
            Blows.shards(this, "minecraft:prismarine", place, 20, 0.8D);
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!level().isClientSide()) {
            links.cut();
            omens.discard();
        }
        super.remove(reason);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        flight.save(out);
        out.putBoolean("Grounded", isGrounded());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        flight.load(in);
        entityData.set(TORN, phase() == 3);
        entityData.set(GROUNDED, isTorn() || in.getBoolean("Grounded"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8F;
    }
}
