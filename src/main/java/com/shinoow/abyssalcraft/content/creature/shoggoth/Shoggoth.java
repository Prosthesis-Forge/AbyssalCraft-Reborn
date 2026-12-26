package com.shinoow.abyssalcraft.content.creature.shoggoth;

import com.shinoow.abyssalcraft.api.ACPluginRegistry;
import com.shinoow.abyssalcraft.api.ACPluginRegistry.Role;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.creature.ai.WorshipGoal;
import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.behavior.Acid;
import com.shinoow.abyssalcraft.content.creature.behavior.Hunting;
import com.shinoow.abyssalcraft.content.creature.behavior.ShadowEntityEffects;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothOozeBlock;
import com.shinoow.abyssalcraft.content.creature.demon.DemonAnimal;
import com.shinoow.abyssalcraft.content.creature.demon.EvilAnimal;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.platform.item.FoodCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

import javax.annotation.Nullable;

/**
 * A shoggoth of any size. It climbs, eats to grow or multiply, fights with acid, leaves ooze behind and raises
 * monoliths together with others. When nothing happens it lies on the ground as a pool. A lesser one flattens itself to
 * get through low gaps, the usual ones imitate sounds, and a greater one splits when it is nearly dead.
 */
public final class Shoggoth extends ModeledMob implements EntityPartCompat.Parent {

    /** The food that makes a lesser shoggoth grow and the others give birth. */
    private static final int MEAL = 8;
    private static final String GROW = "misc.grow";
    private static final String BIRTH = "misc.birth";
    private static final String SPLIT = "misc.split";
    private static final String BUILD = "misc.build";
    private static final String STONE = "abyssalcraft:monolith_stone";
    private static final int GROWING = 40;
    private static final int SPLITTING = 30;
    /** The ticks without a target after which it becomes a pool, and how long it stays one at most. */
    private static final int CALM = 400;
    private static final int RESTING = 1200;
    private static final double WAKING = 6.0D;
    /** The height of the flat body, which passes gaps of one block. */
    private static final float LOW = 0.9F;
    private static final int FLAT_AT_LEAST = 40;
    private static final int NEXT_SQUEEZE = 60;
    /** For how long its mouths stay open after it has imitated a sound. */
    private static final int SPEAKING = 25;
    private static final CreatureAnimations.Cue FLATTENED = new CreatureAnimations.Cue("misc.flat", true, -1);
    private static final EntityDataAccessor<Integer> KIND =
        SynchedEntityData.defineId(Shoggoth.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLAT =
        SynchedEntityData.defineId(Shoggoth.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_SPLIT =
        SynchedEntityData.defineId(Shoggoth.class, EntityDataSerializers.BOOLEAN);
    /** The id of the creature that it holds in its body, or 0. */
    private static final EntityDataAccessor<Integer> HELD =
        SynchedEntityData.defineId(Shoggoth.class, EntityDataSerializers.INT);

    private final ShoggothSize size;
    private final EntityPartCompat.Part<Shoggoth> head;
    private final EntityPartCompat.Part<Shoggoth> body;
    private final EntityPartCompat.Part<?>[] parts;
    private final ShoggothFight fight;
    private final Mimicry mimicry = new Mimicry(this);
    private int food;
    /** For how many ticks it has not got on although it wants to. */
    private int stuck;
    private int flatUntil;
    private int nextSqueeze;
    private int monolithTimer;
    private int buildingUntil;
    /** Where the monolith rises that it presses a stone for. */
    private BlockPos site;
    private int speaksUntil;

    Shoggoth(EntityType<? extends Monster> type, Level level, ShoggothSize size) {
        super(type, level);
        this.size = size;
        head = new EntityPartCompat.Part<>(this, "head", size.head.width(), size.head.height());
        body = new EntityPartCompat.Part<>(this, "body", size.body.width(), size.body.height());
        parts = new EntityPartCompat.Part<?>[] {head, body};
        fight = new ShoggothFight(this, size);
        moves().add(RestGoal.REST).lastsUntilStopped().onStart(() -> setFlat(true));
        moves().add(RestGoal.RISE).lasts(30, 0, 0).onCommand().onStart(() -> {
            Blows.sound(this, "entity.slime.squish", 1.0F, 0.5F);
            if (hasRoom(position())) setFlat(false);
        });
        moves().add(BUILD).lasts(40, 1, 12).onCommand().windingUp(this::press)
            .hits(() -> Blows.sound(this, "block.basalt.place", 1.5F, 0.5F));
        if (size == ShoggothSize.LESSER) {
            moves().add(GROW).lasts(GROWING, 1, 0).onCommand().windingUp(this::tremble).hits(this::grow);
        } else {
            moves().add(BIRTH).lasts(6, 2, 12).onCommand();
        }
        if (size == ShoggothSize.GREATER) {
            moves().add(SPLIT).lasts(SPLITTING, 2, 18).onCommand().windingUp(this::tremble).hits(this::split);
        }
    }

    static AttributeSupplier.Builder createAttributes(ShoggothSize size) {
        return createAttributes(size.health, size.damage, 0.25D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
            .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(KIND, 0);
        data.define(FLAT, false);
        data.define(HAS_SPLIT, false);
        data.define(HELD, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FLAT.equals(key)) refreshDimensions();
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new RestGoal<>(this, WAKING, CALM, this::mayRest));
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(8, new BuildMonolithGoal(this));
        goalSelector.addGoal(9, new WorshipGoal(this));
    }

    @Override
    protected void registerPrey() {
        super.registerPrey();
        Hunting.hunt(this, 20, Shoggoth::isFood);
    }

    private static boolean isFood(LivingEntity creature) {
        return creature instanceof Animal || creature instanceof AmbientCreature || creature instanceof WaterAnimal
            || creature instanceof DemonAnimal || creature instanceof EvilAnimal || creature instanceof Spider
            || ACPluginRegistry.has(Role.SHOGGOTH_FOOD, creature.getType());
    }

    public ShoggothKind kind() {
        return ShoggothKind.byNumber(entityData.get(KIND));
    }

    private void setKind(ShoggothKind kind) {
        entityData.set(KIND, kind.ordinal());
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public boolean onClimbable() {
        return horizontalCollision;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        place(head, size.head);
        place(body, size.body);
        if (kind() == ShoggothKind.SHADOW) ShadowEntityEffects.tickParticles(this);
        if (isInWater()) setDeltaMovement(getDeltaMovement().add(getLookAngle().scale(0.005D)));
    }

    private void place(EntityPartCompat.Part<?> part, ShoggothSize.Part place) {
        double angle = Math.toRadians(getYRot());
        double up = isFlat() ? place.up() * LOW / size.height : place.up();
        part.setPos(getX() - Math.sin(angle) * place.forward(), getY() + up, getZ() + Math.cos(angle) * place.forward());
        part.setYRot(getYRot());
        part.setXRot(getXRot());
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        monolithTimer++;
        if (ACConfig.shoggothOoze.get()) leaveOoze();
        if (tickCount % 20 == 0 && food >= MEAL) useMeal((ServerLevel) level());
        if (tickCount % 40 == 0 && ACConfig.consumeItems.get()) swallowItems();
        LivingEntity target = getTarget();
        if (target != null && !target.isAlive()) target = null;
        if (target != null) dissolveTheWay(target);
        if ((tickCount + getId()) % 10 == 0) changeShape(target);
        fight.tick();
        if (size == ShoggothSize.NORMAL) mimicry.tick();
    }

    // Shape

    /** Whether it is a pool on the ground, or flattened to pass a gap one block high. */
    public boolean isFlat() {
        return entityData.get(FLAT);
    }

    private void setFlat(boolean flat) {
        entityData.set(FLAT, flat);
        flatUntil = tickCount + FLAT_AT_LEAST;
    }

    @Nullable
    @Override
    protected EntityDimensions bodySize() {
        return isFlat() ? EntityDimensions.scalable(getType().getWidth(), LOW) : null;
    }

    private void changeShape(@Nullable LivingEntity target) {
        if (size == ShoggothSize.GREATER && !hasSplit() && getHealth() < getMaxHealth() / 3.0F
            && !moves().is(SPLIT) && moves().phase() != Moves.Phase.ACTING) moves().start(SPLIT);
        if (!isFlat()) {
            if (size == ShoggothSize.LESSER && target != null) lookForGap(target);
        } else if (tickCount >= flatUntil && !moves().is(RestGoal.REST) && hasRoom(position())
            && !leadsThroughGap(getNavigation().getPath())) {
            setFlat(false);
        }
    }

    /** Whether it could stand upright at a place. */
    private boolean hasRoom(Vec3 place) {
        return level().noCollision(this, getType().getDimensions().makeBoundingBox(place).deflate(0.01D));
    }

    private boolean leadsThroughGap(@Nullable Path path) {
        if (path == null || path.isDone()) return false;
        for (int node = path.getNextNodeIndex(); node < path.getNodeCount(); node++) {
            if (!hasRoom(path.getEntityPosAtNode(this, node))) return true;
        }
        return false;
    }

    /** If no way leads to the target, it tries whether one does for a flat body. */
    private void lookForGap(LivingEntity target) {
        if (tickCount < nextSqueeze || !onGround() || moves().current() != null || Reach.gap(this, target) < 1.5D) return;
        nextSqueeze = tickCount + NEXT_SQUEEZE;
        Path upright = getNavigation().getPath();
        if (upright == null || upright.isDone()) upright = getNavigation().createPath(target, 0);
        if (upright != null && upright.canReach()) return;
        getNavigation().stop();
        setFlat(true);
        Path flat = getNavigation().createPath(target, 0);
        if (flat != null && flat.canReach()) getNavigation().moveTo(flat, 1.0D);
        else setFlat(false);
    }

    private boolean mayRest() {
        return onGround() && !isInWater() && !isBuilding() && !wantsMonolith() && food < MEAL
            && (!moves().is(RestGoal.REST) || moves().time(0.0F) < RESTING);
    }

    /** The body swells and trembles before it changes. */
    private void tremble(int tick) {
        if (tick % 8 != 0) return;
        Blows.sound(this, "entity.slime.squish", 1.0F, 0.5F + tick * 0.015F);
        fight.slime(4 + tick / 4);
    }

    /** Whether it has already given a part of itself away. */
    private boolean hasSplit() {
        return entityData.get(HAS_SPLIT);
    }

    /** Two or three lesser ones tear themselves off. */
    private void split() {
        entityData.set(HAS_SPLIT, true);
        playSound(ModSounds.event("shoggoth.birth"), 1.5F, 0.7F);
        fight.slime(40);
        int count = 2 + getRandom().nextInt(2);
        for (int index = 0; index < count; index++) {
            Shoggoth part = bear((ServerLevel) level(), ShoggothEntities.LESSER_SHOGGOTH.get());
            if (part == null) continue;
            part.setTarget(getTarget());
            part.moves().start(RestGoal.RISE);
            Vec3 way = Vec3.directionFromRotation(0.0F, getYRot() + 90.0F + 360.0F * index / count).scale(0.45D);
            part.setDeltaMovement(way.x, 0.3D, way.z);
        }
    }

    // Whom it has swallowed, see ShoggothFight

    void setHeld(@Nullable LivingEntity victim) {
        entityData.set(HELD, victim == null ? 0 : victim.getId());
    }

    private boolean holds(Entity other) {
        return other.getId() == entityData.get(HELD);
    }

    /** The body does not push out whom it holds. */
    @Override
    public void push(Entity other) {
        if (!holds(other)) super.push(other);
    }

    @Override
    protected void doPush(Entity other) {
        if (!holds(other)) super.doPush(other);
    }

    // Food

    @Override
    public void onKill(LivingEntity victim) {
        if (isFood(victim)) eat(Mth.ceil(victim.getBbHeight() * victim.getBbWidth() * 4.0F));
    }

    private void eat(int points) {
        food += points;
        playSound(ModSounds.event("shoggoth.consume"), 1.0F, getVoicePitch());
    }

    private void swallowItems() {
        for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox())) {
            if (FoodCompat.isFood(item.getItem())) eat(item.getItem().getCount());
            else playSound(ModSounds.vanilla("entity.item.break"), 1.0F, 1.0F);
            item.discard();
        }
    }

    private void useMeal(ServerLevel level) {
        if (size == ShoggothSize.LESSER) {
            Moves.Phase phase = moves().phase();
            if (!isFlat() && (phase == Moves.Phase.NONE || phase == Moves.Phase.RECOVERING)) moves().start(GROW);
            return;
        }
        food -= MEAL;
        Shoggoth young = bear(level, (size == ShoggothSize.GREATER ? ShoggothEntities.SHOGGOTH : ShoggothEntities.LESSER_SHOGGOTH).get());
        if (young == null) return;
        if (moves().current() == null) moves().start(BIRTH);
        playSound(ModSounds.event("shoggoth.birth"), 1.0F,
            (getRandom().nextFloat() - getRandom().nextFloat()) * 0.2F + 1.0F);
        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && getRandom().nextInt(3) == 0) young.startRiding(fight.lob(target, 0.8D, 8.0F));
        else young.moves().start(RestGoal.RISE);
    }

    /** Puts another one of the same kind and name into the world where this one is. */
    @Nullable
    private Shoggoth bear(ServerLevel level, EntityType<Shoggoth> type) {
        Shoggoth young = MobSpawnCompat.create(type, level);
        if (young == null) return null;
        young.absMoveTo(getX(), getY(), getZ(), getYRot(), getXRot());
        MobSpawnCompat.finalizeSpawn(level, young, MobSpawnType.BREEDING);
        young.setKind(kind());
        if (hasCustomName()) young.setCustomName(getCustomName());
        return level.addFreshEntity(young) ? young : null;
    }

    /** Becomes the larger kind. */
    private void grow() {
        if (food < MEAL) return;
        food -= MEAL;
        Shoggoth grown = MobSpawnCompat.spawnInPlaceOf((ServerLevel) level(), this, ShoggothEntities.SHOGGOTH.get());
        if (grown == null) return;
        grown.setKind(kind());
        grown.setTarget(getTarget());
        fight.slime(30);
        discard();
    }

    // Acid

    /** A shoggoth that wants to get to its target and does not get on dissolves what is in its way. */
    private void dissolveTheWay(LivingEntity target) {
        double reach = getBbWidth() * 1.5D;
        boolean stands = moves().current() == null && getDeltaMovement().horizontalDistanceSqr() < 1.0E-6D
            && distanceToSqr(target) > reach * reach + target.getBbWidth();
        stuck = stands ? stuck + 1 : 0;
        if (stuck > 0 && stuck % 20 == 0 && mayDissolve()) sprayAcid(target.getY() >= getY());
    }

    private boolean mayDissolve() {
        return level() instanceof ServerLevel server && LevelCompat.canMobsGrief(server);
    }

    /**
     * A shoggoth that cannot get on covers everything around it in acid, which burns creatures and dissolves the layer
     * of blocks at its top or at its feet.
     */
    private void sprayAcid(boolean upwards) {
        AABB area = getBoundingBox().inflate(1.0D, 0.0D, 1.0D);
        DamageSource source = ACDamageTypes.source(this, ACDamageTypes.ACID);
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, area, other -> other != this)) {
            Acid.burn(victim, source, 4.5F - distanceTo(victim), size.corrosion);
        }
        int y = Mth.floor(upwards ? area.maxY : area.minY);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(area.minX), y, Mth.floor(area.minZ),
            Mth.floor(area.maxX), y, Mth.floor(area.maxZ))) Acid.melt(level(), pos, this);
        ((ServerLevel) level()).sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY(0.5D), getZ(), 40,
            getBbWidth() * 0.5D, getBbHeight() * 0.3D, getBbWidth() * 0.5D, 0.1D);
    }

    // Damage

    @Override
    public void afterBlow(Entity target) {
        if (target instanceof LivingEntity victim) kind().blow.accept(victim);
    }

    @Override
    protected float piercingDamage() {
        return 3.0F;
    }

    /** Solid ground cannot hold a shoggoth: it dissolves what it is stuck in, unless that is a monolith. */
    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        if (isImmuneTo(source)) return false;
        if (source.is(DamageTypes.IN_WALL)) {
            if (!mayDissolve() || level().getBlockState(blockPosition()).is(BaseBlocks.MONOLITH_STONE.get())) return false;
            if (DamageCompat.cooldown(this) <= 10) sprayAcid(true);
        }
        float before = getHealth();
        boolean hurt = super.takeDamage(source, amount);
        if (hurt) fight.hurt(before - getHealth());
        return hurt;
    }

    @Override
    public boolean hurtPart(EntityPartCompat.Part<?> part, DamageSource source, float amount) {
        return takeDamage(source, amount);
    }

    private static boolean isImmuneTo(DamageSource source) {
        return source.is(DamageTypes.CACTUS)
            || source.is(DamageTypeTags.IS_PROJECTILE) && !ACConfig.no_projectile_damage_immunity.get();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public EntityPartCompat.Part<?>[] getParts() {
        return parts;
    }

    // Ooze

    private void leaveOoze() {
        BlockPos pos = BlockPos.containing(getX() - 0.25D, getY(), getZ() - 0.25D);
        leaveOoze(pos);
        if (size == ShoggothSize.LESSER) return;
        leaveOoze(pos.west());
        leaveOoze(pos.north());
        leaveOoze(pos.west().north());
    }

    private void leaveOoze(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        BlockState ooze = ShoggothBlocks.SHOGGOTH_OOZE.get().defaultBlockState();
        if (state.is(ooze.getBlock())) {
            int layers = state.getValue(ShoggothOozeBlock.LAYERS);
            if (layers < 8 && tickCount % 10 == 0 && getRandom().nextInt(5) == 0) {
                level().setBlockAndUpdate(pos, state.setValue(ShoggothOozeBlock.LAYERS, layers + 1));
            }
        } else if (state.canBeReplaced() && state.getFluidState().isEmpty() && ooze.canSurvive(level(), pos)) {
            level().setBlockAndUpdate(pos, ooze);
        }
    }

    // Monoliths, see BuildMonolithGoal

    boolean wantsMonolith() {
        int cooldown = ACConfig.monolithBuildingCooldown.get();
        return cooldown > 0 && monolithTimer >= cooldown && isFree();
    }

    void hasMonolith() {
        monolithTimer = 0;
    }

    void postponeMonolith() {
        monolithTimer -= 200;
    }

    /** Whether the shoggoth neither fights nor builds. */
    boolean isFree() {
        return getTarget() == null && !isBuilding();
    }

    boolean isBuilding() {
        return tickCount < buildingUntil;
    }

    void build(int ticks) {
        buildingUntil = tickCount + ticks;
    }

    /** Begins to press a stone for the monolith out of the body. */
    void pressStone(BlockPos site) {
        this.site = site;
        moves().start(BUILD);
    }

    boolean isAtStone() {
        return moves().is(BUILD);
    }

    /** Whether the stone is out, a moment before the shoggoth can walk again. */
    boolean hasPressedStone() {
        return isAtStone() && moves().phase() != Moves.Phase.WINDING_UP;
    }

    private void press(int tick) {
        if (site != null) {
            double yaw = Mth.atan2(site.getZ() + 0.5D - getZ(), site.getX() + 0.5D - getX()) * Mth.RAD_TO_DEG - 90.0D;
            setYRot(Mth.approachDegrees(getYRot(), (float) yaw, 12.0F));
            setYHeadRot(getYRot());
        }
        if (tick % 10 == 4) Blows.sound(this, "entity.slime.squish", 1.0F, 0.4F);
        if (tick < 16 || tick % 4 != 0) return;
        Blows.shards(this, STONE, position().add(Body.facing(this).scale(getBbWidth() * 0.8D)).add(0.0D, 0.4D, 0.0D), 3, 0.15D);
    }

    // Data

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        setKind(ShoggothKind.of(level.getLevel()));
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("ShoggothType", kind().ordinal());
        out.putInt("FoodLevel", food);
        out.putInt("MonolithTimer", monolithTimer);
        out.putBoolean("Flat", isFlat());
        out.putBoolean("Split", hasSplit());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        setKind(ShoggothKind.byNumber(in.getInt("ShoggothType")));
        food = in.getInt("FoodLevel");
        monolithTimer = in.getInt("MonolithTimer");
        setFlat(in.getBoolean("Flat"));
        entityData.set(HAS_SPLIT, in.getBoolean("Split"));
    }

    // Look

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> {
            CreatureAnimations.Cue cue = moves().cue();
            return cue == null && isFlat() ? FLATTENED : cue;
        });
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == Mimicry.EVENT) speaksUntil = tickCount + SPEAKING;
        else super.handleEntityEvent(event);
    }

    /** How loud it speaks with a voice that is not its own, from 0 to 1, on a client. */
    public float voice(float partialTick) {
        return Mth.clamp((speaksUntil - tickCount - partialTick) / SPEAKING, 0.0F, 1.0F);
    }

    /** How far a lesser one has come in growing, from 0 to 1. */
    public float growth(float partialTick) {
        return moves().is(GROW) ? Math.min(moves().time(partialTick) / GROWING, 1.0F) : 0.0F;
    }

    /** How far a greater one has shrunk since it split, from 0 to 1. */
    public float shrinkage(float partialTick) {
        if (moves().is(SPLIT)) return Mth.clamp((moves().time(partialTick) - SPLITTING) / 10.0F, 0.0F, 1.0F);
        return hasSplit() ? 1.0F : 0.0F;
    }

    @Override
    protected String lootTable() {
        return kind().lootTable();
    }

    /** A pool makes no noise. */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return moves().is(RestGoal.REST) ? null : ModSounds.event("shoggoth.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("shoggoth.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("shoggoth.death");
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(ModSounds.event("shoggoth.step"), 0.15F, 1.0F);
    }
}
