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
import com.shinoow.abyssalcraft.content.creature.projectile.AcidProjectile;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.phys.AABB;

/**
 * A shoggoth of any size. It climbs, eats to grow or multiply, fights with acid, leaves ooze behind and raises
 * monoliths together with others.
 */
public final class Shoggoth extends ModeledMob implements EntityPartCompat.Parent {

    /** The food that makes a lesser shoggoth grow and the others give birth. */
    private static final int MEAL = 8;
    private static final EntityDataAccessor<Integer> KIND =
        SynchedEntityData.defineId(Shoggoth.class, EntityDataSerializers.INT);

    private final ShoggothSize size;
    private final EntityPartCompat.Part<Shoggoth> head;
    private final EntityPartCompat.Part<Shoggoth> body;
    private final EntityPartCompat.Part<?>[] parts;
    private int food;
    private int spitDelay;
    private int monolithTimer;
    private int buildingUntil;

    Shoggoth(EntityType<? extends Monster> type, Level level, ShoggothSize size) {
        super(type, level);
        this.size = size;
        head = new EntityPartCompat.Part<>(this, "head", size.head.width(), size.head.height());
        body = new EntityPartCompat.Part<>(this, "body", size.body.width(), size.body.height());
        parts = new EntityPartCompat.Part<?>[] {head, body};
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
        part.setPos(getX() - Math.sin(angle) * place.forward(), getY() + place.up(), getZ() + Math.cos(angle) * place.forward());
        part.setYRot(getYRot());
        part.setXRot(getXRot());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        monolithTimer++;
        if (ACConfig.shoggothOoze.get()) leaveOoze();
        if (tickCount % 20 == 0 && food >= MEAL) useMeal((ServerLevel) level());
        if (tickCount % 40 == 0 && ACConfig.consumeItems.get()) swallowItems();
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) attackWithAcid(target);
    }

    // Food

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim) {
        if (isFood(victim)) eat(Mth.ceil(victim.getBbHeight() * victim.getBbWidth() * 4.0F));
        return super.killedEntity(level, victim);
    }

    private void eat(int points) {
        food += points;
        playSound(ModSounds.event("shoggoth.consume"), 1.0F, getVoicePitch());
    }

    private void swallowItems() {
        for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox())) {
            if (FoodCompat.isFood(item.getItem())) eat(item.getItem().getCount());
            else playSound(SoundEvents.ITEM_BREAK, 1.0F, 1.0F);
            item.discard();
        }
    }

    private void useMeal(ServerLevel level) {
        food -= MEAL;
        if (size == ShoggothSize.LESSER) {
            Shoggoth grown = MobSpawnCompat.spawnInPlaceOf(level, this, ShoggothEntities.SHOGGOTH.get());
            if (grown == null) return;
            grown.setKind(kind());
            discard();
            return;
        }
        Shoggoth young = MobSpawnCompat.create((size == ShoggothSize.GREATER ? ShoggothEntities.SHOGGOTH : ShoggothEntities.LESSER_SHOGGOTH).get(), level);
        if (young == null) return;
        young.absMoveTo(getX(), getY(), getZ(), getYRot(), getXRot());
        MobSpawnCompat.finalizeSpawn(level, young, MobSpawnType.BREEDING);
        young.setKind(kind());
        if (hasCustomName()) young.setCustomName(getCustomName());
        if (!level.addFreshEntity(young)) return;
        playSound(ModSounds.event("shoggoth.birth"), 1.0F,
            (getRandom().nextFloat() - getRandom().nextFloat()) * 0.2F + 1.0F);
        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && getRandom().nextInt(3) == 0) young.startRiding(spit(target, 0.8F, 8.0F));
    }

    // Acid

    private void attackWithAcid(LivingEntity target) {
        double distance = distanceToSqr(target);
        double reach = getBbWidth() * 1.5D;
        if (tickCount % 20 == 0 && distance > reach * reach + target.getBbWidth() && mayDissolve()
            && getDeltaMovement().horizontalDistanceSqr() < 1.0E-6D) sprayAcid(target.getY() >= getY());
        if (spitDelay > 0) spitDelay--;
        int frequency = ACConfig.acidSpitFrequency.get();
        if (frequency <= 0 || spitDelay > 0 || distance <= 32.0D
            || size == ShoggothSize.LESSER && !ACConfig.hardcoreMode.get()) return;
        spitDelay = frequency;
        spit(target, 1.0F, 12.0F);
    }

    private AcidProjectile spit(LivingEntity target, float velocity, float inaccuracy) {
        AcidProjectile acid = MobSpawnCompat.create(ProjectileEntities.ACID_PROJECTILE.get(), level());
        acid.setOwner(this);
        acid.absMoveTo(getX(), getEyeY() - 0.1D, getZ(), getYRot(), getXRot());
        double x = target.getX() - getX();
        double z = target.getZ() - getZ();
        acid.shoot(x, target.getEyeY() - acid.getY() + Math.sqrt(x * x + z * z) * 0.2D, z, velocity, inaccuracy);
        playSound(ModSounds.event("shoggoth.shoot"), 1.0F, 1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
        level().addFreshEntity(acid);
        return acid;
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
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity victim) kind().blow.accept(victim);
        return hurt;
    }

    @Override
    protected float piercingDamage() {
        return 3.0F;
    }

    /** Solid ground cannot hold a shoggoth: it dissolves what it is stuck in, unless that is a monolith. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_WALL) && !level().isClientSide()) {
            if (!mayDissolve() || level().getBlockState(blockPosition()).is(BaseBlocks.MONOLITH_STONE.get())) return false;
            if (invulnerableTime <= 10) sprayAcid(true);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean hurtPart(EntityPartCompat.Part<?> part, DamageSource source, float amount) {
        return hurt(source, amount);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypes.CACTUS)
            || source.is(DamageTypeTags.IS_PROJECTILE) && !ACConfig.no_projectile_damage_immunity.get()
            || super.isInvulnerableTo(source);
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
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        setKind(ShoggothKind.byNumber(in.getInt("ShoggothType")));
        food = in.getInt("FoodLevel");
        monolithTimer = in.getInt("MonolithTimer");
    }

    @Override
    protected String lootTable() {
        return kind().lootTable();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("shoggoth.idle");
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
