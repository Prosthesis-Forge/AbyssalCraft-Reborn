package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.plague.Infection;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.creature.ai.ACWallClimberNavigation;
import com.shinoow.abyssalcraft.core.registry.ModSounds;

/** Wall-climbing Spawn of Cha'garoth with Dread Plague melee. */
public final class ChagarothSpawnMob extends EliteMob {

    public ChagarothSpawnMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.CHAGAROTH_SPAWN);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new ACWallClimberNavigation(this, level);
    }

    @Override
    public boolean onClimbable() {
        return horizontalCollision;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt) Infection.dread(target);
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("dreadspawn.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("dreadspawn.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("dreadspawn.death");
    }
}