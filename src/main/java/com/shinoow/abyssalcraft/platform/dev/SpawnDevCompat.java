package com.shinoow.abyssalcraft.platform.dev;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;

import java.util.List;

//? if forge {
import net.minecraftforge.event.ForgeEventFactory;
//?} else {
/*import net.neoforged.neoforge.event.EventHooks;
*///?}

/** Asks the game which creatures it could let appear. */
public final class SpawnDevCompat {

    /** A creature and the object by which the game knows its choice again. */
    public record Choice(EntityType<?> type, int weight, Object identity) {}

    private SpawnDevCompat() {}

    public static List<Choice> choices(ServerLevel level, BlockPos pos, MobCategory category) {
        WeightedRandomList<SpawnerData> ofBiome = level.getBiome(pos).value().getMobSettings().getMobs(category);
        //? if forge {
        WeightedRandomList<SpawnerData> all = ForgeEventFactory.getPotentialSpawns(level, category, pos, ofBiome);
        //?} else {
        /*WeightedRandomList<SpawnerData> all = EventHooks.getPotentialSpawns(level, category, pos, ofBiome);
        *///?}
        return all.unwrap().stream().map(entry -> new Choice(entry.type, entry.getWeight().asInt(), entry)).toList();
    }
}
