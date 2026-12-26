package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.creature.projectile.DreadSlug;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * A lump of dread flesh. Five of a size melt into the next one, larger ones give birth to smaller ones and fall apart
 * when they die. The small one bites and leaps at others, {@link DreadSpitter} and {@link DreadBeast} are the larger ones.
 */
public final class DreadSpawn extends DreadFlesh {

    static final String BIRTH = "misc.birth";
    static final String STUNNED = "misc.stunned";

    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(DreadSpawn.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SACS = SynchedEntityData.defineId(DreadSpawn.class, EntityDataSerializers.INT);

    private static final double CROWD = 32.0D;
    private static final int MOST_AT_BIRTH = 4;
    /** From how far away they gather to become one, as long as nobody disturbs them. */
    private static final double GATHERING = 8.0D;
    /** How long they leave each other alone after somebody has stopped that. */
    private static final int PAUSE = 100;
    private static final double SLUG_GRAVITY = 0.03D;

    enum Size {
        SMALL(20.0D, 6.0D, 0.11D, 16.0D, 0.0D, 2.0D, 1.25F),
        GREATER(50.0D, 12.0D, 0.14D, 42.0D, 0.2D, 5.0D, 0.8F),
        LESSER_BEAST(100.0D, 18.0D, 0.12D, 42.0D, 0.4D, 0.0D, 0.5F);

        final double health;
        final double damage;
        final double speed;
        final double sight;
        final double steadiness;
        /** How close five of them have to be in a fight to melt together. */
        final double mergeRange;
        final float voice;

        Size(double health, double damage, double speed, double sight, double steadiness, double mergeRange, float voice) {
            this.health = health;
            this.damage = damage;
            this.speed = speed;
            this.sight = sight;
            this.steadiness = steadiness;
            this.mergeRange = mergeRange;
            this.voice = voice;
        }

        AttributeSupplier.Builder attributes() {
            return createAttributes(health, damage, speed)
                .add(Attributes.FOLLOW_RANGE, sight)
                .add(Attributes.KNOCKBACK_RESISTANCE, steadiness);
        }
    }

    private final Size size;
    @Nullable
    private final DreadSpitter spitter;
    @Nullable
    private final DreadBeast beast;
    @Nullable
    private DreadFusion fusion;
    private int fusesAgainAt;
    /** What it is about to give birth to. */
    @Nullable
    private EntityType<DreadSpawn> child;
    private boolean bitten;
    /** Those that melted into a larger one leave nothing behind. */
    private boolean fallsApart = true;

    DreadSpawn(EntityType<? extends Monster> type, Level level, Size size) {
        super(type, level);
        this.size = size;
        spitter = size == Size.GREATER ? new DreadSpitter(this) : null;
        beast = size == Size.LESSER_BEAST ? new DreadBeast(this) : null;
        if (size == Size.SMALL) {
            moves().add("attack.bite").lasts(8, 2, 9).reach(1.0D).turning(25.0F, 0.0F).when(target -> isFree())
                .hits(() -> {
                    Blows.sound(this, "entity.evoker_fangs.attack", 0.5F, 1.5F);
                    Blows.strikeTarget(this, 1.5D, 1.0F);
                });
            moves().add("attack.leap").lasts(12, 12, 8).cooldown(60).reach(1.5D, 6.0D).turning(25.0F, 0.0F).when(target -> isFree())
                .windingUp(tick -> {
                    if (tick == 3) Blows.sound(this, "entity.spider.ambient", 0.8F, 1.6F);
                })
                .acting(this::leap);
        }
        if (size != Size.LESSER_BEAST) moves().add(DreadFusion.MERGE).lasts(DreadFusion.MELTING_TICKS, 0, 0).onCommand();
        moves().add(RestGoal.RISE).lasts(size == Size.SMALL ? 16 : size == Size.GREATER ? 26 : 34, 0, 0).onCommand();
    }

    /** Throws itself at the target and bites whom it lands on. */
    private void leap(int tick) {
        LivingEntity target = getTarget();
        if (target == null) return;
        if (tick == 0) {
            bitten = false;
            Blows.sound(this, "entity.slime.jump_small", 1.0F, 0.8F);
            Body.leap(this, target.position(), 0.42D, 0.9D);
        }
        if (tick < 2 || bitten || Reach.gap(this, target) > 0.5D) return;
        bitten = true;
        Blows.sound(this, "entity.evoker_fangs.attack", 0.6F, 1.4F);
        Blows.strikeTarget(this, 0.5D, 1.0F);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(CLIMBING, false);
        data.define(SACS, 0);
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new GatherGoal());
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    float voice() {
        return size.voice;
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
        if (!level().isClientSide()) entityData.set(CLIMBING, horizontalCollision && !(beast != null && beast.isCharging()));
    }

    /** The sacs on the back of a beast that nobody has broken yet. */
    public int sacs() {
        return entityData.get(SACS);
    }

    void setSacs(int sacs) {
        entityData.set(SACS, sacs);
    }

    @Override
    protected float piercingDamage() {
        return size == Size.LESSER_BEAST ? 3.0F : 1.5F;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return super.checkSpawnRules(level, spawnType)
            && (!(level instanceof ServerLevel server) || nearby(server, getType(), CROWD).size() < MOST_AT_BIRTH);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        ServerLevel level = (ServerLevel) level();
        if (fusion != null) fusion.tick(this);
        if (!isAlive()) return;
        switch (size) {
            case SMALL -> lookForOthers(level, CommonEntities.GREATER_DREAD_SPAWN.get(), 10);
            case GREATER -> {
                spitter.tick();
                lookForOthers(level, CommonEntities.LESSER_DREADBEAST.get(), 4);
                conceive(level, CommonEntities.DREAD_SPAWN.get(), 2000, ACConfig.dreadSpawnSpawnLimit.get());
            }
            case LESSER_BEAST -> {
                if (sacs() == 0) return;
                conceive(level, CommonEntities.DREAD_SPAWN.get(), 400, ACConfig.dreadSpawnSpawnLimit.get());
                conceive(level, CommonEntities.GREATER_DREAD_SPAWN.get(), 10000, ACConfig.greaterDreadSpawnSpawnLimit.get());
            }
        }
        if (child != null && isFree() && moves().current() == null && !isPassenger()) moves().start(BIRTH);
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (!hurt) return false;
        if (fusion != null) fusion.stop();
        if (beast != null && isAlive()) beast.hurt(source, amount);
        return true;
    }

    @Override
    public void die(DamageSource source) {
        if (fallsApart && size != Size.SMALL && level() instanceof ServerLevel level) {
            EntityType<DreadSpawn> part = size == Size.GREATER ? CommonEntities.DREAD_SPAWN.get()
                : CommonEntities.GREATER_DREAD_SPAWN.get();
            spawn(level, part, position());
            spawn(level, part, position());
        }
        super.die(source);
    }

    /** Whether it is not about to become a part of something else. */
    boolean isFree() {
        return fusion == null;
    }

    /** The first one to look around chooses four others. */
    private void lookForOthers(ServerLevel level, EntityType<DreadSpawn> result, int limit) {
        if (tickCount % 20 != 0 || !canFuse()) return;
        List<DreadSpawn> others = nearby(level, getType(), getTarget() == null ? GATHERING : size.mergeRange);
        others.removeIf(other -> other == this || !other.canFuse());
        if (others.size() < DreadFusion.PARTS - 1 || nearby(level, result, CROWD).size() >= limit) return;
        others.sort(Comparator.comparingDouble(this::distanceToSqr));
        new DreadFusion(this, others.subList(0, DreadFusion.PARTS - 1), result);
    }

    private boolean canFuse() {
        return isFree() && tickCount >= fusesAgainAt && moves().current() == null && hurtTime == 0 && !isPassenger();
    }

    void join(DreadFusion fusion) {
        this.fusion = fusion;
    }

    void breakOff() {
        fusion = null;
        fusesAgainAt = tickCount + PAUSE;
        if (moves().is(DreadFusion.MERGE)) moves().stop();
    }

    void vanish() {
        fallsApart = false;
        discard();
    }

    /** Lets something larger rise in its place. */
    void riseAs(EntityType<DreadSpawn> type) {
        vanish();
        Blows.sound(this, "entity.slime.death", 1.5F, 0.5F);
        shred(position().add(0.0D, 0.6D, 0.0D), 40, 0.7D);
        DreadSpawn risen = spawn((ServerLevel) level(), type, position());
        if (risen != null) risen.setTarget(getTarget());
    }

    /** Those in one heap do not push each other away. */
    @Override
    protected void doPush(Entity other) {
        if (fusion == null || !(other instanceof DreadSpawn spawn) || spawn.fusion != fusion) super.doPush(other);
    }

    private void conceive(ServerLevel level, EntityType<DreadSpawn> type, int interval, int limit) {
        if (tickCount % interval == 0 && nearby(level, type, CROWD).size() < limit) child = type;
    }

    /** Throws a small one out of its back. */
    void giveBirth() {
        if (child == null) return;
        Vec3 back = position().add(0.0D, getBbHeight(), 0.0D);
        DreadSpawn born = spawn((ServerLevel) level(), child, back);
        child = null;
        Blows.sound(this, "entity.slime.squish", 1.5F, 0.6F);
        shred(back, 16, 0.3D);
        if (born == null) return;
        double angle = getRandom().nextDouble() * Math.PI * 2.0D;
        EntityCompat.push(born, Math.cos(angle) * 0.25D, 0.35D, Math.sin(angle) * 0.25D);
        born.setTarget(getTarget());
    }

    /**
     * Spits a slug at the target.
     *
     * @param aside how many degrees it misses the target
     */
    void spit(double speed, float aside) {
        LivingEntity target = getTarget();
        DreadSlug slug = target == null ? null : MobSpawnCompat.create(ProjectileEntities.DREAD_SLUG.get(), level());
        if (slug == null) return;
        slug.setOwner(this);
        slug.hitAtOnce();
        slug.absMoveTo(getX(), getEyeY() - 0.1D, getZ(), getYRot(), getXRot());
        Vec3 way = target.position().subtract(slug.position()).add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
        double ticks = way.horizontalDistance() / speed;
        way = way.add(0.0D, SLUG_GRAVITY * ticks * ticks * 0.5D, 0.0D).yRot((float) Math.toRadians(aside));
        slug.shoot(way.x, way.y, way.z, (float) speed, 1.0F);
        level().addFreshEntity(slug);
        Blows.sound(this, "entity.llama.spit", 1.2F, 0.6F * size.voice);
    }

    private List<DreadSpawn> nearby(ServerLevel level, EntityType<?> type, double range) {
        return level.getEntitiesOfClass(DreadSpawn.class, getBoundingBox().inflate(range),
            other -> other.isAlive() && other.getType() == type);
    }

    @Nullable
    private DreadSpawn spawn(ServerLevel level, EntityType<DreadSpawn> type, Vec3 place) {
        DreadSpawn spawn = MobSpawnCompat.create(type, level);
        if (spawn == null) return null;
        spawn.absMoveTo(place.x, place.y, place.z, getYRot(), 0.0F);
        level.addFreshEntity(spawn);
        spawn.moves().start(RestGoal.RISE);
        return spawn;
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        if (beast != null) out.putInt("Sacs", sacs());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        if (beast != null && in.has("Sacs")) setSacs(in.getInt("Sacs"));
    }

    /** Crawls to the others with whom it is about to become one. The first of them waits. */
    private final class GatherGoal extends Goal {

        private GatherGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return fusion != null && !fusion.isMelting();
        }

        @Override
        public void start() {
            getNavigation().stop();
        }

        @Override
        public void tick() {
            if (fusion == null || fusion.core() == DreadSpawn.this) return;
            getLookControl().setLookAt(fusion.core());
            if (getNavigation().isDone()) getNavigation().moveTo(fusion.core(), 1.3D);
        }
    }
}
