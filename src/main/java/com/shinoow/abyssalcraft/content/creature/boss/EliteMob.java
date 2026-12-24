package com.shinoow.abyssalcraft.content.creature.boss;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import com.shinoow.abyssalcraft.content.creature.base.ACMob;
import com.shinoow.abyssalcraft.core.registry.ModSounds;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;

import com.shinoow.abyssalcraft.core.config.ACConfig;

/** One of the eight elites and boss minions. */
public class EliteMob extends ACMob implements GeoEntity {

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private final EliteKind kind;

    public EliteMob(EntityType<? extends Monster> type, Level level, EliteKind kind) {
        super(type, level);
        this.kind = kind;
        applyHardcoreAttributes();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Static mesh.
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    public EliteKind kind() {
        return kind;
    }

    @Override
    protected float hardcoreChipBaseDamage() {
        return switch (kind) {
            case DREADGUARD, SKELETON_GOLIATH, SHUB_OFFSPRING, GATEKEEPER_MINION -> 3.0F;
            case REMNANT, CHAGAROTH_FIST, CHAGAROTH_SPAWN -> 1.5F;
            case DRAGON_MINION -> 0.0F;
        };
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes(EliteKind kind) {
        return ACMob.createAttributes()
                .add(Attributes.MAX_HEALTH, kind.health())
                .add(Attributes.ATTACK_DAMAGE, kind.attack())
                .add(Attributes.MOVEMENT_SPEED, kind.speed())
                .add(Attributes.FOLLOW_RANGE, kind.followRange())
                .add(Attributes.ARMOR, kind.armor())
            .add(Attributes.ARMOR_TOUGHNESS, kind == EliteKind.DREADGUARD ? 4.0D : 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, kind.knockbackResistance());
    }

    private void applyHardcoreAttributes() {
        if (!ACConfig.hardcoreMode.get()) return;
        var health = getAttribute(Attributes.MAX_HEALTH);
        var attack = getAttribute(Attributes.ATTACK_DAMAGE);
        if (health != null) health.setBaseValue(kind.health() * 2.0D);
        if (attack != null) attack.setBaseValue(kind.attack() * 2.0D);
        setHealth(getMaxHealth());
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        if (!super.checkSpawnRules(level, spawnType)) return false;
        if (kind != EliteKind.SHUB_OFFSPRING) return true;
        if (getY() < level.getSeaLevel()) return false;
        if (!(level instanceof Level actual)) return false;
        if (!actual.isNight()) return false;
        int phase = actual.dimensionType().moonPhase(actual.getDayTime());
        return phase == 0 || getRandom().nextFloat() + 0.01F > phase / 7.0F;
    }

    // Per-kind elite sounds. Dreadguard keeps its full idle/hit/death set; the remnant's scream is its ambient. Kinds
    // without a bespoke sound fall through to the vanilla mob defaults.
    @Override
    protected SoundEvent getAmbientSound() {
        return switch (kind) {
            case DREADGUARD -> ModSounds.event("dreadguard.idle");
            case REMNANT -> ModSounds.event("remnant.scream");
            default -> super.getAmbientSound();
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return kind == EliteKind.DREADGUARD ? ModSounds.event("dreadguard.hit") : super.getHurtSound(source);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return kind == EliteKind.DREADGUARD ? ModSounds.event("dreadguard.death") : super.getDeathSound();
    }
}
