package com.shinoow.abyssalcraft.platform.creature;

import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

//? if forge {
import net.minecraftforge.event.level.LevelEvent;
//?} else {
/*import net.neoforged.neoforge.event.level.LevelEvent;
*///?}

/** The creatures from which the game picks one that is about to appear by itself. */
public final class SpawnPool {

    public interface Rules {

        void adjust(ServerLevel level, BlockPos pos, MobCategory category, SpawnPool pool);
    }

    /** A creature with its weight and the size of its groups. */
    public record Entry(EntityType<?> type, int weight, int min, int max) {}

    /** The game asks twice, before and after its choice, and knows its choice again only by identity. */
    private static final Map<Entry, SpawnerData> KNOWN = new ConcurrentHashMap<>();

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
            new SpawnerData(added.type(), added.weight(), added.min(), added.max())));
    }

    /** Adds what lives in the biome. */
    public void addAll(Biome biome) {
        biome.getMobSettings().getMobs(event.getMobCategory()).unwrap().forEach(event::addSpawnerData);
    }

    public void removeIf(Predicate<EntityType<?>> unwanted) {
        for (SpawnerData entry : List.copyOf(event.getSpawnerDataList())) {
            if (unwanted.test(entry.type)) event.removeSpawnerData(entry);
        }
    }
}
