package com.shinoow.abyssalcraft.platform.creature;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.minecraft.world.entity.SpawnPlacementTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
*///?}

//? if >=26.1 {
/*import net.minecraft.world.entity.animal.AgeableWaterCreature;
*///?} else {
import net.minecraft.world.entity.animal.WaterAnimal;
//?}

/** Registers where the mod's creatures may spawn. */
public final class SpawnPlacementCompat {

    private record Entry<T extends Mob>(Supplier<EntityType<T>> type, boolean inWater, SpawnPlacements.SpawnPredicate<T> rule) {}

    private static final List<Entry<?>> ENTRIES = new ArrayList<>();

    private SpawnPlacementCompat() {}

    public static Set<String> registeredIds() {
        Set<String> ids = new TreeSet<>();
        ENTRIES.forEach(entry -> ids.add(BuiltInRegistries.ENTITY_TYPE.getKey(entry.type().get()).getPath()));
        return ids;
    }

    /** On the ground and in the dark, like the monsters of the game. */
    public static <T extends Monster> void registerGroundMonster(Supplier<EntityType<T>> type) {
        ENTRIES.add(new Entry<>(type, false, Monster::checkMonsterSpawnRules));
    }

    public static <T extends Animal> void registerGroundAnimal(Supplier<EntityType<T>> type) {
        ENTRIES.add(new Entry<>(type, false, Animal::checkAnimalSpawnRules));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static <T extends Bat> void registerAmbientBat(Supplier<EntityType<T>> type) {
        ENTRIES.add(new Entry<>(type, false, (bat, level, reason, pos, random) ->
            Bat.checkBatSpawnRules((EntityType) bat, level, reason, pos, random)));
    }

    public static <T extends Squid> void registerSquid(Supplier<EntityType<T>> type) {
        ENTRIES.add(new Entry<>(type, true,
            /*? if >=26.1 {*//*AgeableWaterCreature::checkSurfaceAgeableWaterCreatureSpawnRules*//*?} else {*/WaterAnimal::checkSurfaceWaterAnimalSpawnRules/*?}*/));
    }

    /** Hands the rules to the game when it asks for them. */
    public static void attach(IEventBus modBus) {
        //? if forge {
        modBus.addListener((SpawnPlacementRegisterEvent event) -> ENTRIES.forEach(entry -> register(event, entry)));
        //?} else {
        /*modBus.addListener((RegisterSpawnPlacementsEvent event) -> ENTRIES.forEach(entry -> register(event, entry)));
        *///?}
    }

    //? if forge {
    private static <T extends Mob> void register(SpawnPlacementRegisterEvent event, Entry<T> entry) {
        event.register(entry.type().get(), entry.inWater() ? SpawnPlacements.Type.IN_WATER : SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entry.rule(), SpawnPlacementRegisterEvent.Operation.AND);
    }
    //?} else {
    /*private static <T extends Mob> void register(RegisterSpawnPlacementsEvent event, Entry<T> entry) {
        event.register(entry.type().get(), entry.inWater() ? SpawnPlacementTypes.IN_WATER : SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entry.rule(), RegisterSpawnPlacementsEvent.Operation.AND);
    }
    *///?}
}
