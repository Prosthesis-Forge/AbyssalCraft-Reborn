package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.projectile.DreadSlug;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import java.util.List;

/**
 * A lump of dread flesh. Five of a size merge into the next one, larger ones give birth to smaller ones and fall apart
 * when they die.
 */
public final class DreadSpawn extends DreadMob implements RangedAttackMob {

    private static final double CROWD = 32.0D;
    private static final int MERGING = 5;
    private static final int MOST_AT_BIRTH = 4;

    enum Size {
        SMALL(20.0D, 6.0D, 0.11D, 16.0D, 0.0D, 0.0F, 2.0D),
        GREATER(50.0D, 12.0D, 0.14D, 42.0D, 0.2D, 8.0F, 5.0D),
        LESSER_BEAST(100.0D, 18.0D, 0.12D, 42.0D, 0.4D, 15.0F, 0.0D);

        final double health;
        final double damage;
        final double speed;
        final double sight;
        final double steadiness;
        final float spitRange;
        final double mergeRange;

        Size(double health, double damage, double speed, double sight, double steadiness, float spitRange,
             double mergeRange) {
            this.health = health;
            this.damage = damage;
            this.speed = speed;
            this.sight = sight;
            this.steadiness = steadiness;
            this.spitRange = spitRange;
            this.mergeRange = mergeRange;
        }

        AttributeSupplier.Builder attributes() {
            return createAttributes(health, damage, speed)
                .add(Attributes.FOLLOW_RANGE, sight)
                .add(Attributes.KNOCKBACK_RESISTANCE, steadiness);
        }
    }

    private final Size size;
    /** Those that merged into a larger one leave nothing behind. */
    private boolean fallsApart = true;

    DreadSpawn(EntityType<? extends Monster> type, Level level, Size size) {
        super(type, level);
        this.size = size;
        if (size != Size.SMALL && !level.isClientSide()) goalSelector.addGoal(1, new SpitGoal());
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
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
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
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        switch (size) {
            case SMALL -> merge(server, CommonEntities.GREATER_DREAD_SPAWN.get(), 10);
            case GREATER -> {
                merge(server, CommonEntities.LESSER_DREADBEAST.get(), 4);
                giveBirth(server, CommonEntities.DREAD_SPAWN.get(), 2000, ACConfig.dreadSpawnSpawnLimit.get());
            }
            case LESSER_BEAST -> {
                giveBirth(server, CommonEntities.DREAD_SPAWN.get(), 400, ACConfig.dreadSpawnSpawnLimit.get());
                giveBirth(server, CommonEntities.GREATER_DREAD_SPAWN.get(), 10000,
                    ACConfig.greaterDreadSpawnSpawnLimit.get());
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        if (fallsApart && size != Size.SMALL && level() instanceof ServerLevel server) {
            EntityType<DreadSpawn> part = size == Size.GREATER ? CommonEntities.DREAD_SPAWN.get()
                : CommonEntities.GREATER_DREAD_SPAWN.get();
            spawn(server, part);
            spawn(server, part);
        }
        super.die(source);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        DreadSlug slug = MobSpawnCompat.create(ProjectileEntities.DREAD_SLUG.get(), level());
        if (slug == null) return;
        slug.setOwner(this);
        slug.absMoveTo(getX(), getEyeY() - 0.1D, getZ(), getYRot(), getXRot());
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dy = target.getEyeY() - slug.getY() + Math.sqrt(dx * dx + dz * dz) * 0.2D;
        slug.shoot(dx, dy, dz, 1.6F, 12.0F);
        playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
        level().addFreshEntity(slug);
    }

    private void merge(ServerLevel level, EntityType<DreadSpawn> result, int limit) {
        if (tickCount % 20 != 0) return;
        List<DreadSpawn> group = nearby(level, getType(), size.mergeRange);
        if (group.size() < MERGING || nearby(level, result, CROWD).size() >= limit) return;
        // The first one to look around takes four others.
        group.remove(this);
        for (DreadSpawn other : group.subList(0, MERGING - 1)) other.vanish();
        vanish();
        spawn(level, result);
    }

    private void vanish() {
        fallsApart = false;
        discard();
    }

    private void giveBirth(ServerLevel level, EntityType<DreadSpawn> child, int interval, int limit) {
        if (tickCount % interval == 0 && nearby(level, child, CROWD).size() < limit) spawn(level, child);
    }

    private List<DreadSpawn> nearby(ServerLevel level, EntityType<?> type, double range) {
        return level.getEntitiesOfClass(DreadSpawn.class, getBoundingBox().inflate(range),
            other -> other.isAlive() && other.getType() == type);
    }

    private void spawn(ServerLevel level, EntityType<DreadSpawn> type) {
        DreadSpawn child = MobSpawnCompat.create(type, level);
        if (child == null) return;
        child.absMoveTo(getX(), getY(), getZ(), getYRot(), getXRot());
        level.addFreshEntity(child);
    }

    /** Spits at a target that a blow cannot reach. */
    private final class SpitGoal extends RangedAttackGoal {

        private SpitGoal() {
            super(DreadSpawn.this, 0.4D, 20, size.spitRange);
        }

        @Override
        public boolean canUse() {
            return outOfReach() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return outOfReach() && super.canContinueToUse();
        }

        private boolean outOfReach() {
            LivingEntity target = getTarget();
            return target != null
                && (distanceToSqr(target) > 225.0D || target.getY() > getY() + 4.0D || !target.onGround());
        }
    }
}
