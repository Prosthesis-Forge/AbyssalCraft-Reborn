package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** A guard of Cha'garoth, who breathes dread. */
public final class DreadguardMob extends EliteMob {

    public DreadguardMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.DREADGUARD);
        breathes(Breath.Kind.DREADGUARD);
    }

    @Override
    public void afterBlow(Entity target) {
        Infection.dread(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("dreadguard.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("dreadguard.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("dreadguard.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
}
