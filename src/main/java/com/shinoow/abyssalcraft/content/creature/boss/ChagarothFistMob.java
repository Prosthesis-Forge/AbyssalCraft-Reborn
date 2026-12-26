package com.shinoow.abyssalcraft.content.creature.boss;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** A fist of Cha'garoth, which crawls on its fingers. */
public final class ChagarothFistMob extends EliteMob {

    public ChagarothFistMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.CHAGAROTH_FIST);
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SPIDER_STEP;
    }
}
