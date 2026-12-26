package com.shinoow.abyssalcraft.platform.creature;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.minecraft.world.entity.SpawnPlacementTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
*///?}

/** Registers where the mod's creatures may spawn. */
public final class SpawnPlacementCompat {

    private record Entry<T extends Mob>(Supplier<EntityType<T>> type, @Nullable Liquid liquid, SpawnPlacements.SpawnPredicate<T> rule) {}

    /** In which liquids a creature may spawn. The game knows such a rule by its name. */
    private record Liquid(String name, Predicate<FluidState> test) {}

    private static final List<Entry<?>> ENTRIES = new ArrayList<>();

    private SpawnPlacementCompat() {}

    public static Set<String> registeredIds() {
        Set<String> ids = new TreeSet<>();
        ENTRIES.forEach(entry -> ids.add(BuiltInRegistries.ENTITY_TYPE.getKey(entry.type().get()).getPath()));
        return ids;
    }

    /** On the ground and in the dark, like the monsters of the game. */
    public static <T extends Monster> void registerGroundMonster(Supplier<EntityType<T>> type) {
        ENTRIES.add(new Entry<>(type, null, Monster::checkMonsterSpawnRules));
    }

    public static <T extends Animal> void registerGroundAnimal(Supplier<EntityType<T>> type) {
        ENTRIES.add(new Entry<>(type, null, Animal::checkAnimalSpawnRules));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static <T extends Bat> void registerAmbientBat(Supplier<EntityType<T>> type) {
        ENTRIES.add(new Entry<>(type, null, (bat, level, reason, pos, random) ->
            Bat.checkBatSpawnRules((EntityType) bat, level, reason, pos, random)));
    }

    /** In the middle of a liquid, with more of it above and below. */
    public static <T extends Mob> void registerSwimmer(Supplier<EntityType<T>> type, String name, Predicate<FluidState> liquid) {
        ENTRIES.add(new Entry<>(type, new Liquid(name, liquid), (swimmer, level, reason, pos, random) ->
            liquid.test(level.getFluidState(pos.below())) && liquid.test(level.getFluidState(pos.above()))));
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
        event.register(entry.type().get(), entry.liquid() == null ? SpawnPlacements.Type.ON_GROUND
                : SpawnPlacements.Type.create(entry.liquid().name(), (level, pos, type) -> entry.liquid().test().test(level.getFluidState(pos))),
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entry.rule(), SpawnPlacementRegisterEvent.Operation.AND);
    }
    //?} else {
    /*private static <T extends Mob> void register(RegisterSpawnPlacementsEvent event, Entry<T> entry) {
        event.register(entry.type().get(), entry.liquid() == null ? SpawnPlacementTypes.ON_GROUND
                : (level, pos, type) -> entry.liquid().test().test(level.getFluidState(pos)),
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entry.rule(), RegisterSpawnPlacementsEvent.Operation.AND);
    }
    *///?}
}
