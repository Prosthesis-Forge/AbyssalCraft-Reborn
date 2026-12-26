package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

//? if <1.21 {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobType;
//?} else {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
*///?}

//? if >=26.1 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}

/** A monster with one set of hooks for the methods whose form depends on the Minecraft version. */
public abstract class MonsterCompat extends Monster implements StrikingMob {

    protected MonsterCompat(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    /** Registers the synced fields. Runs while the entity is being constructed. */
    protected void defineSyncedData(SyncedData data) {}

    protected void saveData(DataWriter out) {}

    protected void loadData(DataReader in) {}

    /** Runs once when the monster enters the world for the first time. */
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {}

    /** Runs every tick on the server while the monster lives, after its goals. */
    protected void serverStep() {}

    /** The monster killed somebody. */
    public void onKill(LivingEntity victim) {}

    /** Whether the sun sets a creature that fears it on fire in this moment. */
    protected final boolean isHitBySun() {
        //? if >=26.1 {
        /*float light = getLightLevelDependentMagicValue();
        return level().environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN, position())
            && light > 0.5F && getRandom().nextFloat() * 30.0F < (light - 0.4F) * 2.0F
            && !isInWaterOrRain() && !isInPowderSnow && !wasInPowderSnow
            && level().canSeeSky(BlockPos.containing(getX(), getEyeY(), getZ()));
        *///?} else {
        return isSunBurnTick();
        //?}
    }

    /** Takes damage and returns whether it hurt. */
    protected boolean takeDamage(DamageSource source, float amount) {
        //? if >=26.1 {
        /*return super.hurtServer((ServerLevel) level(), source, amount);
        *///?} else {
        return super.hurt(source, amount);
        //?}
    }

    /** Whether the monster stays in a peaceful world. From 26.1 on its entity type decides, see {@link EntityTypeCompat#monster}. */
    protected boolean staysInPeaceful() {
        return false;
    }

    /**
     * Whether this is a flying giant: blocks stop it, but neither they nor fluids do anything else to it. The game goes
     * several times a tick through all blocks that a body touches, which takes milliseconds when there are thousands.
     */
    protected boolean isFlyingGiant() {
        return false;
    }

    @Override
    public void move(MoverType mover, Vec3 wanted) {
        if (!isFlyingGiant() || noPhysics) {
            super.move(mover, wanted);
            return;
        }
        Vec3 way = GiantCollision.collide(this, wanted);
        noPhysics = true;
        super.move(mover, way);
        noPhysics = false;
        horizontalCollision = !Mth.equal(way.x, wanted.x) || !Mth.equal(way.z, wanted.z);
        verticalCollision = way.y != wanted.y;
        verticalCollisionBelow = verticalCollision && wanted.y < 0.0D;
        setOnGround(verticalCollisionBelow);
        Vec3 speed = getDeltaMovement();
        setDeltaMovement(Mth.equal(way.x, wanted.x) ? speed.x : 0.0D, verticalCollision ? 0.0D : speed.y,
            Mth.equal(way.z, wanted.z) ? speed.z : 0.0D);
    }

    /** The world does this on both sides before it takes note of the parts. */
    @Override
    public void setLevelCallback(EntityInLevelCallback callback) {
        super.setLevelCallback(callback);
        EntityPartCompat.number(this);
    }

    /** The size of the body while it is not that of its type, otherwise {@code null}. After a change call {@code refreshDimensions()}. */
    @Nullable
    protected EntityDimensions bodySize() {
        return null;
    }

    /** The space that its model takes up, if that is more than its box. */
    public AABB drawnBox() {
        return getBoundingBox();
    }

    //? if <26.1 {
    /** What is in view when any part of it is: the game does not draw an entity whose box it does not see. */
    @Override
    public final AABB getBoundingBoxForCulling() {
        return drawnBox();
    }
    //?}

    /** The loot table under {@code entities/} to use in place of the one of the type, or {@code null}. */
    protected String lootTable() {
        return null;
    }

    //? if >=26.1 {
    /*@Override
    protected boolean isAffectedByBlocks() {
        return !isFlyingGiant() && super.isAffectedByBlocks();
    }

    @Override
    protected boolean updateFluidInteraction() {
        return !isFlyingGiant() && super.updateFluidInteraction();
    }

    @Override
    protected final void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        serverStep();
    }

    @Override
    public final boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return takeDamage(source, amount);
    }

    @Override
    public final boolean killedEntity(ServerLevel level, LivingEntity victim, DamageSource source) {
        onKill(victim);
        return super.killedEntity(level, victim, source);
    }

    @Override
    protected final void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled) {
        String table = lootTable();
        if (table == null) super.dropFromLootTable(level, source, playerKilled);
        else dropFromLootTable(level, source, playerKilled, ResourceKey.create(Registries.LOOT_TABLE, ACRef.id("entities/" + table)));
    }

    @Override
    protected final void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        saveData(DataCompat.writer(output));
    }

    @Override
    protected final void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        loadData(DataCompat.reader(input));
    }
    *///?} else {
    @Override
    protected boolean updateInWaterStateAndDoFluidPushing() {
        return !isFlyingGiant() && super.updateInWaterStateAndDoFluidPushing();
    }

    @Override
    protected final void customServerAiStep() {
        super.customServerAiStep();
        serverStep();
    }

    @Override
    public final boolean hurt(DamageSource source, float amount) {
        return takeDamage(source, amount);
    }

    @Override
    public final boolean killedEntity(ServerLevel level, LivingEntity victim) {
        onKill(victim);
        return super.killedEntity(level, victim);
    }

    @Override
    protected final boolean shouldDespawnInPeaceful() {
        return !staysInPeaceful() && super.shouldDespawnInPeaceful();
    }

    @Override
    public final void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        saveData(DataCompat.writer(tag, level().registryAccess()));
    }

    @Override
    public final void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        loadData(DataCompat.reader(tag, level().registryAccess()));
    }
    //?}

    //? if <1.21 {
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions size = bodySize();
        return size == null ? super.getDimensions(pose) : size;
    }

    @Override
    protected final void defineSynchedData() {
        super.defineSynchedData();
        defineSyncedData(entityData::define);
    }

    @Override
    public final SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                              MobSpawnType reason, SpawnGroupData group, CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group, tag);
        onSpawn(level, difficulty);
        return result;
    }

    @Override
    protected final ResourceLocation getDefaultLootTable() {
        String table = lootTable();
        return table == null ? super.getDefaultLootTable() : ACRef.id("entities/" + table);
    }

    @Override
    public final MobType getMobType() {
        return CreatureTraits.mobType(this, super.getMobType());
    }

    @Override
    public final boolean canBreatheUnderwater() {
        return getType().is(CreatureTraits.CAN_BREATHE_UNDER_WATER);
    }
    //?} else {
    /*@Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions size = bodySize();
        return size == null ? super.getDefaultDimensions(pose) : size;
    }

    @Override
    protected final void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        defineSyncedData(builder::define);
    }

    @Override
    public final SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                              MobSpawnType reason, SpawnGroupData group) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
        onSpawn(level, difficulty);
        return result;
    }
    *///?}

    //? if >=1.21 && <26.1 {
    /*@Override
    protected final ResourceKey<LootTable> getDefaultLootTable() {
        String table = lootTable();
        return table == null ? super.getDefaultLootTable()
            : ResourceKey.create(Registries.LOOT_TABLE, ACRef.id("entities/" + table));
    }
    *///?}
}
