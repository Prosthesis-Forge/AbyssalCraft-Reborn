package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.content.creature.boss.BossKind;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.EliteKind;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.AbstractShoggoth;

import net.minecraft.world.entity.LivingEntity;

/** Modern equivalent of the legacy IOmotholEntity || IShoggothEntity check. */
public final class EldritchEntities {

    private EldritchEntities() {}

    public static boolean isEldritch(LivingEntity entity) {
        if (entity instanceof AbstractShoggoth) return true;
        if (entity.getType() == GhoulEntities.OMOTHOL_GHOUL.get()
                || entity.getType() == GhoulEntities.SHADOW_GHOUL.get()
                || entity.getType() == LegacyEntities.SHADOW_CREATURE.get()
                || entity.getType() == LegacyEntities.SHADOW_MONSTER.get()
                || entity.getType() == LegacyEntities.SHADOW_BEAST.get()) return true;
        if (entity instanceof BossMob boss) {
            return boss.kind() == BossKind.JZAHAR || boss.kind() == BossKind.SACTHOTH;
        }
        return entity instanceof EliteMob elite
            && (elite.kind() == EliteKind.REMNANT || elite.kind() == EliteKind.GATEKEEPER_MINION);
    }
}