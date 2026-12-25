package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

//? if <1.21 {
import net.minecraft.world.entity.MobType;
//?}

/**
 * What kind of creature something is. The entity type tags of vanilla 1.21 decide it on every version; 1.20.1 has no
 * such tags of its own, so there the vanilla creatures answer for themselves.
 */
public final class CreatureTraits {

    public static final TagKey<EntityType<?>> UNDEAD = tag("undead");
    public static final TagKey<EntityType<?>> ARTHROPOD = tag("arthropod");
    public static final TagKey<EntityType<?>> CAN_BREATHE_UNDER_WATER = tag("can_breathe_under_water");

    private CreatureTraits() {}

    public static boolean isUndead(LivingEntity creature) {
        //? if <1.21 {
        return creature.getMobType() == MobType.UNDEAD;
        //?} else {
        /*return EntityTypeCompat.is(creature.getType(), UNDEAD);
        *///?}
    }

    //? if <1.21 {
    static MobType mobType(LivingEntity creature, MobType fallback) {
        EntityType<?> type = creature.getType();
        return EntityTypeCompat.is(type, UNDEAD) ? MobType.UNDEAD : EntityTypeCompat.is(type, ARTHROPOD) ? MobType.ARTHROPOD : fallback;
    }
    //?}

    private static TagKey<EntityType<?>> tag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, ACRef.parse("minecraft:" + path));
    }
}
