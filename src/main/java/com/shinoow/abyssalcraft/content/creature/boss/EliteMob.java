package com.shinoow.abyssalcraft.content.creature.boss;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.core.registry.ModSounds;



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
