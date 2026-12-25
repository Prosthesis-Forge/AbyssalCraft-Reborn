package com.shinoow.abyssalcraft.content.creature;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.demon.AnimalKind;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.creature.SpawnPool;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/** Changes which creatures appear by themselves, where the options or the depth decide and not just the biome. */
public final class NaturalSpawns {

    /** This far above the bottom, the creatures of the Dark Realm rise into the wasteland and the Dreadlands. */
    private static final int DARK_REALM_RISE = 24;

    private static final TagKey<Biome> EVIL_ANIMALS = biomes("evil_animal_spawns");
    private static final TagKey<Biome> WATERSIDE = biomes("dictionary_aquatic_spawns");
    private static final TagKey<Biome> VANILLA_WATERSIDE = biomes("vanilla_aquatic_spawns");
    private static final TagKey<Biome> DARK_OFFSPRING = biomes("dark_offspring_spawns");
    private static final TagKey<Biome> MORE_DARK_OFFSPRING = biomes("dark_offspring_double_spawns");

    private NaturalSpawns() {}

    public static void adjust(ServerLevel level, BlockPos pos, MobCategory category, SpawnPool pool) {
        ResourceKey<Level> dimension = level.dimension();
        if (category == MobCategory.MONSTER) {
            boolean wasteland = dimension == ACDimensions.ABYSSAL_WASTELAND;
            boolean dreadlands = dimension == ACDimensions.DREADLANDS;
            if ((wasteland || dreadlands) && pos.getY() <= LevelCompat.bottom(level) + DARK_REALM_RISE) {
                pool.removeIf(type -> true);
                pool.addAll(biome(level, ACBiomes.DARK_REALM));
            } else if (dreadlands && level.getBiome(pos).is(ACBiomes.DARKLANDS)) {
                pool.removeIf(type -> !EntityTypeCompat.is(type, CreatureKinds.SHADOW));
                pool.addAll(biome(level, ACBiomes.DREADLANDS));
            } else {
                addByBiome(level.getBiome(pos), pool);
            }
            if (wasteland && ACConfig.no_spectral_dragons.get()) {
                pool.removeIf(type -> type == BossEntities.DRAGON_MINION.get());
            }
        }
        if (ACConfig.purgeMobSpawns.get() && ACRef.of(dimension).getNamespace().equals(ModInfo.MOD_ID)) {
            pool.removeIf(type -> !EntityType.getKey(type).getNamespace().equals(ModInfo.MOD_ID));
        }
    }

    private static Biome biome(ServerLevel level, ResourceKey<Biome> biome) {
        return RegistryCompat.holder(level, Registries.BIOME, biome).value();
    }

    private static void addByBiome(Holder<Biome> biome, SpawnPool pool) {
        if (biome.is(EVIL_ANIMALS)) {
            for (AnimalKind kind : AnimalKind.values()) add(pool, DemonEntities.evilType(kind).get(), ACConfig.evilAnimalSpawnWeight.get());
        }
        if (biome.is(BiomeTags.IS_NETHER)) {
            for (AnimalKind kind : AnimalKind.values()) add(pool, DemonEntities.demonType(kind).get(), ACConfig.demonAnimalSpawnWeight.get());
        }
        if (biome.is(ACConfig.depthsGhoulBiomeDictSpawn.get() ? WATERSIDE : VANILLA_WATERSIDE)) {
            add(pool, GhoulEntities.DEPTHS_GHOUL.get(), 1);
        }
        if (biome.is(ACConfig.abyssalZombieBiomeDictSpawn.get() ? WATERSIDE : VANILLA_WATERSIDE)) {
            add(pool, CommonEntities.ABYSSAL_ZOMBIE.get(), 10);
        }
        if (biome.is(MORE_DARK_OFFSPRING)) {
            add(pool, BossEntities.SHUB_OFFSPRING.get(), ACConfig.darkOffspringSpawnWeight.get() * 2);
        } else if (biome.is(DARK_OFFSPRING)) {
            add(pool, BossEntities.SHUB_OFFSPRING.get(), ACConfig.darkOffspringSpawnWeight.get());
        }
    }

    private static void add(SpawnPool pool, EntityType<?> type, int weight) {
        if (weight > 0) pool.add(new SpawnPool.Entry(type, weight, 1, 3));
    }

    /** From 0 at the full moon to 1 at the new moon. */
    public static float moonDarkness(ServerLevel level, BlockPos pos) {
        return 1.0F - LevelCompat.moonBrightness(level, pos);
    }

    private static TagKey<Biome> biomes(String name) {
        return TagKey.create(Registries.BIOME, ACRef.id(name));
    }
}
