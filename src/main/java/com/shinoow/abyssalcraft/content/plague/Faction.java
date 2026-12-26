package com.shinoow.abyssalcraft.content.plague;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.function.Predicate;

/** The factions. Their members cannot hurt each other, and the damage that their kind deals does nothing to them. */
public enum Faction {

    CORALIUM(EffectHooks::isCoraliumCarrier, EffectHooks::isCoraliumImmune, List.of(ACDamageTypes.CORALIUM)),
    DREAD(EffectHooks::isDreadCarrier, EffectHooks::isDreadImmune, List.of(ACDamageTypes.DREAD)),
    ANTIMATTER(AntiEntity.class::isInstance, EffectHooks::isAntimatterImmune, List.of(ACDamageTypes.ANTIMATTER)),
    SHADOW(CreatureKinds::isShadow, CreatureKinds::isShadow, List.of(ACDamageTypes.SHADOW)),
    ELDRITCH(CreatureKinds::isEldritch, CreatureKinds::isEldritch,
        List.of(ACDamageTypes.ACID, DamageTypes.MAGIC, DamageTypes.INDIRECT_MAGIC));

    private static final Faction[] ALL = values();

    private final Predicate<LivingEntity> members;
    private final Predicate<LivingEntity> immune;
    private final List<ResourceKey<DamageType>> damage;

    Faction(Predicate<LivingEntity> members, Predicate<LivingEntity> immune, List<ResourceKey<DamageType>> damage) {
        this.members = members;
        this.immune = immune;
        this.damage = damage;
    }

    /** Whether two creatures belong to the same faction. */
    public static boolean areFriends(LivingEntity one, LivingEntity other) {
        for (Faction faction : ALL) {
            if (faction.members.test(one) && faction.members.test(other)) return true;
        }
        return false;
    }

    /** Whether damage does nothing to a creature because of its faction. */
    public static boolean protects(LivingEntity victim, DamageSource source) {
        LivingEntity attacker = source.getEntity() instanceof LivingEntity living && living != victim ? living : null;
        for (Faction faction : ALL) {
            if (faction.damage.stream().anyMatch(source::is) && faction.immune.test(victim)
                || attacker != null && faction.members.test(attacker) && faction.members.test(victim)) return true;
        }
        return false;
    }
}
