package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.NaturalSpawns;
import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

/** One of the eight elites and boss minions. */
public class EliteMob extends ModeledMob {

    private final EliteKind kind;

    public EliteMob(EntityType<? extends Monster> type, Level level, EliteKind kind) {
        super(type, level);
        this.kind = kind;
    }

    public EliteKind kind() {
        return kind;
    }

    @Override
    protected float piercingDamage() {
        return switch (kind) {
            case DREADGUARD, SKELETON_GOLIATH, SHUB_OFFSPRING, GATEKEEPER_MINION -> 3.0F;
            case REMNANT, CHAGAROTH_FIST, CHAGAROTH_SPAWN -> 1.5F;
            case DRAGON_MINION -> 0.0F;
        };
    }

    public static AttributeSupplier.Builder createAttributes(EliteKind kind) {
        return createAttributes(kind.health(), kind.attack(), kind.speed())
            .add(Attributes.FOLLOW_RANGE, kind.followRange())
            .add(Attributes.ARMOR, kind.armor())
            .add(Attributes.ARMOR_TOUGHNESS, kind == EliteKind.DREADGUARD ? 4.0D : 0.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, kind.knockbackResistance());
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        if (!super.checkSpawnRules(level, spawnType)) return false;
        if (kind != EliteKind.SHUB_OFFSPRING) return true;
        if (getY() < level.getSeaLevel()) return false;
        return level instanceof ServerLevel actual && LevelCompat.isNight(actual)
            && getRandom().nextFloat() < NaturalSpawns.moonDarkness(actual, blockPosition()) + 0.01F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (kind) {
            case DREADGUARD -> ModSounds.event("dreadguard.idle");
            case SHUB_OFFSPRING -> SoundEvents.SHEEP_AMBIENT;
            default -> super.getAmbientSound();
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (kind) {
            case DREADGUARD -> ModSounds.event("dreadguard.hit");
            case SHUB_OFFSPRING -> SoundEvents.SHEEP_HURT;
            default -> super.getHurtSound(source);
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (kind) {
            case DREADGUARD -> ModSounds.event("dreadguard.death");
            case SHUB_OFFSPRING -> SoundEvents.SHEEP_DEATH;
            default -> super.getDeathSound();
        };
    }

    @Override
    protected SoundEvent stepSound() {
        return switch (kind) {
            case DREADGUARD -> SoundEvents.ZOMBIE_STEP;
            case CHAGAROTH_FIST -> SoundEvents.SPIDER_STEP;
            case SHUB_OFFSPRING -> SoundEvents.SHEEP_STEP;
            default -> super.stepSound();
        };
    }

    @Override
    protected float getSoundVolume() {
        return kind == EliteKind.SHUB_OFFSPRING ? 3.0F : super.getSoundVolume();
    }
}
