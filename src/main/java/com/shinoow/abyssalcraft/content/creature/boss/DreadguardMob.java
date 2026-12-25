package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.plague.Infection;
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
}
