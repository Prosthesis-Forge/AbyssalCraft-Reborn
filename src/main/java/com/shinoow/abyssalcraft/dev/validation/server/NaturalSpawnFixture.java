package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.dev.LevelDevCompat;
import com.shinoow.abyssalcraft.platform.dev.SpawnDevCompat;
import com.shinoow.abyssalcraft.platform.dev.SpawnDevCompat.Choice;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Checks which creatures the game picks from where the biome alone does not decide. */
public final class NaturalSpawnFixture {

    private static final int SEARCH_RADIUS = 6400;

    private NaturalSpawnFixture() {}

    public static void run(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        int evil = ACConfig.evilAnimalSpawnWeight.get();
        BlockPos plains = find(overworld, Biomes.PLAINS);
        expect(overworld, plains, Map.of("evil_cow", evil, "evil_pig", evil, "evil_sheep", evil, "evil_chicken", evil, "ghoul", 1));
        expect(overworld, find(overworld, Biomes.FOREST), Map.of("evil_cow", evil, "shuboffspring", ACConfig.darkOffspringSpawnWeight.get()));
        expect(overworld, find(overworld, Biomes.OCEAN), Map.of("depths_ghoul", 1, "abyssalzombie", 10));
        ServerLevel nether = server.getLevel(Level.NETHER);
        int demon = ACConfig.demonAnimalSpawnWeight.get();
        expect(nether, new BlockPos(0, 64, 0), Map.of("demon_cow", demon, "demon_pig", demon, "demon_sheep", demon, "demon_chicken", demon));

        for (ResourceKey<Level> dimension : List.of(ACDimensions.ABYSSAL_WASTELAND, ACDimensions.DREADLANDS)) {
            ServerLevel level = server.getLevel(dimension);
            List<Choice> deep = expect(level, new BlockPos(8, LevelCompat.bottom(level) + 5, 8),
                Map.of("shadowcreature", 60, "shadowmonster", 40, "shadowbeast", 10, "shadow_ghoul", 1));
            require(deep.size() == 7, "at the bottom of " + ACRef.of(dimension) + " live " + deep);
        }
        ServerLevel dreadlands = server.getLevel(ACDimensions.DREADLANDS);
        List<Choice> darklands = expect(dreadlands, find(dreadlands, ACBiomes.DARKLANDS),
            Map.of("dreadspawn", 30, "dreadling", 40, "shadowcreature", 70, "shadowmonster", 50, "shadowbeast", 20));
        require(darklands.stream().allMatch(choice -> isOurs(choice.type())), "in the darklands of the dreadlands live " + darklands);
        ServerLevel wasteland = server.getLevel(ACDimensions.ABYSSAL_WASTELAND);
        BlockPos surface = new BlockPos(8, 64, 8);
        List<Choice> usual = expect(wasteland, surface, Map.of("abyssalzombie", 60, "dragonminion", 1));
        require(usual.stream().anyMatch(choice -> choice.type() == EntityType.ZOMBIE), "no zombies live in the wasteland");
        try (ConfigSwitch purge = new ConfigSwitch(ACConfig.purgeMobSpawns, option -> ACConfig.purgeMobSpawns = option)) {
            purge.set(true);
            List<Choice> purged = expect(wasteland, surface, Map.of("abyssalzombie", 60));
            require(purged.stream().allMatch(choice -> isOurs(choice.type())), "the purged wasteland still has " + purged);
            require(expect(overworld, plains, Map.of("ghoul", 1)).stream().anyMatch(choice -> !isOurs(choice.type())),
                "the overworld is purged as well");
        }
        moon(overworld, plains);
        System.out.println("RR_NATURAL_SPAWN_OK");
    }

    /** Checks the weights of some creatures of the mod, and that the game would recognise each of its choices. */
    private static List<Choice> expect(ServerLevel level, BlockPos pos, Map<String, Integer> weights) {
        List<Choice> choices = SpawnDevCompat.choices(level, pos, MobCategory.MONSTER);
        String place = ACRef.of(level.dimension()) + " " + pos.toShortString();
        weights.forEach((name, weight) -> require(choices.stream().anyMatch(choice ->
            EntityType.getKey(choice.type()).equals(ACRef.id(name)) && choice.weight() == weight),
            "no " + name + " with the weight " + weight + " at " + place + " but " + choices));
        List<Choice> again = SpawnDevCompat.choices(level, pos, MobCategory.MONSTER);
        for (Choice choice : choices) {
            require(again.stream().anyMatch(other -> other.identity() == choice.identity()),
                "the game would not recognise " + choice + " at " + place);
        }
        return choices;
    }

    /** At night, evil animals need the new moon, and dark offspring are the rarer the brighter the moon is. */
    private static void moon(ServerLevel level, BlockPos pos) {
        long time = LevelDevCompat.dayTime(level);
        Mob cow = MobSpawnCompat.create(DemonEntities.EVIL_COW.get(), level);
        Mob offspring = MobSpawnCompat.create(BossEntities.SHUB_OFFSPRING.get(), level);
        for (Mob creature : List.of(cow, offspring)) creature.setPos(Vec3.atBottomCenterOf(pos.atY(LevelCompat.top(level) - 20)));
        try {
            int[] seen = new int[8];
            for (int phase = 0; phase < seen.length; phase++) {
                LevelDevCompat.setDayTime(level, phase * 24000L + 18000L);
                level.updateSkyBrightness();
                require(cow.checkSpawnRules(level, MobSpawnType.NATURAL) == (phase == 4), "an evil cow in phase " + phase + " of the moon");
                for (int attempt = 0; attempt < 1000; attempt++) {
                    if (offspring.checkSpawnRules(level, MobSpawnType.NATURAL)) seen[phase]++;
                }
            }
            require(seen[4] == 1000 && seen[0] < 40, "dark offspring by the phase of the moon: " + Arrays.toString(seen));
            for (int phase = 0; phase < seen.length; phase++) {
                float chance = Math.abs(phase - 4) == 4 ? 0.01F : 1.01F - Math.abs(phase - 4) * 0.25F;
                require(Math.abs(seen[phase] - Math.min(chance, 1.0F) * 1000) < 100, "dark offspring in phase " + phase + ": " + seen[phase]);
            }
            LevelDevCompat.setDayTime(level, 4 * 24000L + 6000L);
            level.updateSkyBrightness();
            require(!cow.checkSpawnRules(level, MobSpawnType.NATURAL) && !offspring.checkSpawnRules(level, MobSpawnType.NATURAL),
                "creatures of the night appear by day");
        } finally {
            LevelDevCompat.setDayTime(level, time);
            level.updateSkyBrightness();
        }
    }

    /** The search knows biomes only in cells of four blocks. At a border, a block of the cell can belong to the neighbour. */
    private static BlockPos find(ServerLevel level, ResourceKey<Biome> biome) {
        var found = level.findClosestBiome3d(candidate -> candidate.is(biome), BlockPos.ZERO.atY(70), SEARCH_RADIUS, 32, 64);
        require(found != null, "no " + ACRef.of(biome) + " within " + SEARCH_RADIUS + " blocks");
        for (BlockPos pos : BlockPos.spiralAround(found.getFirst(), 12, Direction.EAST, Direction.SOUTH)) {
            if (!level.getBiome(pos).is(biome)) continue;
            level.getChunk(pos);
            return pos.immutable();
        }
        throw new IllegalStateException("RR_NATURAL_SPAWN_FAIL no block of " + ACRef.of(biome) + " around " + found.getFirst());
    }

    private static boolean isOurs(EntityType<?> type) {
        return EntityType.getKey(type).getNamespace().equals(ModInfo.MOD_ID);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_NATURAL_SPAWN_FAIL " + message);
    }
}
