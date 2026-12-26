package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.NaturalSpawns;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

/** A dark offspring of Shub-Niggurath. It comes in dark nights and bleats like the goats of its mother. */
public final class DarkOffspringMob extends EliteMob {

    public DarkOffspringMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.SHUB_OFFSPRING);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return super.checkSpawnRules(level, spawnType) && getY() >= level.getSeaLevel()
            && level instanceof ServerLevel actual && LevelCompat.isNight(actual)
            && getRandom().nextFloat() < NaturalSpawns.moonDarkness(actual, blockPosition()) + 0.01F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHEEP_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SHEEP_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHEEP_DEATH;
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SHEEP_STEP;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }
}
