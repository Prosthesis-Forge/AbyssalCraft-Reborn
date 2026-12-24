package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** One of the common creatures of the dread. Their blows pass on the dread plague. */
public class DreadMob extends ModeledMob {

    public DreadMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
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

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
}
