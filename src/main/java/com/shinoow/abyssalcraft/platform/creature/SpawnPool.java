package com.shinoow.abyssalcraft.platform.creature;

import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

//? if forge {
import net.minecraftforge.event.level.LevelEvent;
//?} else {
/*import net.neoforged.neoforge.event.level.LevelEvent;
*///?}

//? if >=26.1 {
/*import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.UniformInt;
*///?} else {
import net.minecraft.util.random.WeightedRandomList;
//?}

//? if >=26.4 {
/*import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.MobSpawnSettings;
*///?}

/** The creatures from which the game picks one that is about to appear by itself. */
public final class SpawnPool {

    public interface Rules {

        void adjust(ServerLevel level, BlockPos pos, MobCategory category, SpawnPool pool);
    }

    /** A creature with its weight and the size of its groups. */
    public record Entry(EntityType<?> type, int weight, int min, int max) {}

    /** The game asks twice, before and after its choice, and knows its choice again only by identity. */
    //? if >=26.1 {
    /*private static final Map<Entry, Weighted<SpawnerData>> KNOWN = new ConcurrentHashMap<>();
    *///?} else {
    private static final Map<Entry, SpawnerData> KNOWN = new ConcurrentHashMap<>();
    //?}

    private final LevelEvent.PotentialSpawns event;

    private SpawnPool(LevelEvent.PotentialSpawns event) {
        this.event = event;
    }

    public static void attach(Rules rules) {
        EventBuses.game().addListener((LevelEvent.PotentialSpawns event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                rules.adjust(level, event.getPos(), event.getMobCategory(), new SpawnPool(event));
            }
        });
    }

    public void add(Entry entry) {
        event.addSpawnerData(KNOWN.computeIfAbsent(entry, added ->
            //? if >=26.4 {
            /*new Weighted<>(new SpawnerData(added.type(), UniformInt.of(added.min(), added.max())), added.weight())));
            *///?} else if >=26.1 {
            /*new Weighted<>(new SpawnerData(added.type(), added.min(), added.max()), added.weight())));
            *///?} else {
            new SpawnerData(added.type(), added.weight(), added.min(), added.max())));
            //?}
    }

    /** Adds what lives in the biome. */
    public void addAll(Biome biome) {
        ofBiome(biome, event.getMobCategory()).unwrap().forEach(event::addSpawnerData);
    }

    public void removeIf(Predicate<EntityType<?>> unwanted) {
        for (var entry : List.copyOf(event.getSpawnerDataList())) {
            if (unwanted.test(type(entry))) event.removeSpawnerData(entry);
        }
    }

    /** One of the creatures that live in the biome, chosen by their weights. */
    public static Optional<EntityType<?>> pick(Biome biome, MobCategory category, RandomSource random) {
        //? if >=26.1 {
        /*return ofBiome(biome, category).getRandom(random).map(SpawnerData::type);
        *///?} else {
        return ofBiome(biome, category).getRandom(random).map(entry -> entry.type);
        //?}
    }

    //? if >=26.1 {
    /*public static WeightedList<SpawnerData> ofBiome(Biome biome, MobCategory category) {
        //? if >=26.4 {
        /^return biome.getAttributes().applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY).getMobsToSpawn(category);
        ^///?} else {
        return biome.getMobSettings().getMobs(category);
        //?}
    }

    public static EntityType<?> type(Weighted<SpawnerData> entry) {
        return entry.value().type();
    }

    public static int weight(Weighted<SpawnerData> entry) {
        return entry.weight();
    }
    *///?} else {
    public static WeightedRandomList<SpawnerData> ofBiome(Biome biome, MobCategory category) {
        return biome.getMobSettings().getMobs(category);
    }

    public static EntityType<?> type(SpawnerData entry) {
        return entry.type;
    }

    public static int weight(SpawnerData entry) {
        return entry.getWeight().asInt();
    }
    //?}
}
