package com.shinoow.abyssalcraft.content.creature;

import javax.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.content.creature.demon.DemonAnimal;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.demon.EvilAnimal;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.npc.Villager;

/** What animals become when they are corrupted, and which of them can be sacrificed. */
public final class CorruptionRegistry {

    private static final Map<EntityType<?>, Supplier<? extends EntityType<? extends Mob>>> ANIMALS =
        new LinkedHashMap<>();

    static {
        ANIMALS.put(EntityType.CHICKEN, DemonEntities.EVIL_CHICKEN);
        ANIMALS.put(EntityType.COW, DemonEntities.EVIL_COW);
        ANIMALS.put(EntityType.PIG, DemonEntities.EVIL_PIG);
        ANIMALS.put(EntityType.SHEEP, DemonEntities.EVIL_SHEEP);
    }

    private CorruptionRegistry() {}

    /** What a farm animal becomes when it turns evil, or null for all others. */
    @Nullable
    public static EntityType<? extends Mob> evilForm(EntityType<?> animal) {
        Supplier<? extends EntityType<? extends Mob>> evil = ANIMALS.get(animal);
        return evil == null ? null : evil.get();
    }

    public static boolean isSacrifice(Mob mob) {
        return mob instanceof Animal || mob instanceof AmbientCreature || mob instanceof WaterAnimal
            || mob instanceof EvilAnimal || mob instanceof DemonAnimal || mob instanceof Spider
            || mob instanceof Villager;
    }
}