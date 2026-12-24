package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.content.creature.boss.ACBossMob;
import com.shinoow.abyssalcraft.content.creature.boss.BossKind;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.EliteKind;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.AbstractShoggoth;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;

/** What kinds of creature a living thing counts as, wherever a rule treats that kind differently. */
public final class CreatureKinds {

    private CreatureKinds() {}

    /** Shoggoths and the beings of Omothol, which most magic of the mod cannot hurt. */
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

    /** The beings of the Dark Realm. */
    public static boolean isShadow(LivingEntity entity) {
        if (entity instanceof AbstractShoggoth shoggoth) return shoggoth.getShoggothType() == 4;
        if (entity instanceof BossMob boss) return boss.kind() == BossKind.SACTHOTH;
        return entity.getType() == GhoulEntities.SHADOW_GHOUL.get()
            || entity.getType() == LegacyEntities.SHADOW_CREATURE.get()
            || entity.getType() == LegacyEntities.SHADOW_MONSTER.get()
            || entity.getType() == LegacyEntities.SHADOW_BEAST.get();
    }

    /** Creatures too powerful to be caged, drained, or brought back from the dead. */
    public static boolean isBoss(LivingEntity entity) {
        return entity instanceof ACBossMob || entity instanceof EliteMob
            || entity instanceof EnderDragon || entity instanceof WitherBoss;
    }
}
