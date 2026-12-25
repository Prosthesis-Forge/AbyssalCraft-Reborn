package com.shinoow.abyssalcraft.content.world.darklands;

import com.mojang.datafixers.util.Pair;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.ParameterUtils.Continentalness;
import terrablender.api.ParameterUtils.Depth;
import terrablender.api.ParameterUtils.Erosion;
import terrablender.api.ParameterUtils.Humidity;
import terrablender.api.ParameterUtils.Temperature;
import terrablender.api.ParameterUtils.Weirdness;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.List;
import java.util.function.Consumer;

/**
 * The parts of the Overworld that belong to the Darklands. A climate without a biome of its own goes to the nearest
 * one, so every climate has one here: the land follows the terrain, and seas, rivers and caves stay those of the game.
 */
public final class DarklandsRegion extends Region {

    private static final Climate.Parameter ANY = Humidity.FULL_RANGE.parameter();

    // How the terrain rises, from the banks of a river to a peak.
    private static final List<Climate.Parameter> VALLEY = List.of(Weirdness.VALLEY.parameter());
    private static final List<Climate.Parameter> LOW = List.of(Weirdness.LOW_SLICE_NORMAL_DESCENDING.parameter(),
        Weirdness.LOW_SLICE_VARIANT_ASCENDING.parameter());
    private static final List<Climate.Parameter> MIDDLE = List.of(Weirdness.MID_SLICE_NORMAL_ASCENDING.parameter(),
        Weirdness.MID_SLICE_NORMAL_DESCENDING.parameter(), Weirdness.MID_SLICE_VARIANT_ASCENDING.parameter(),
        Weirdness.MID_SLICE_VARIANT_DESCENDING.parameter());
    private static final List<Climate.Parameter> HIGH = List.of(
        Weirdness.span(Weirdness.HIGH_SLICE_NORMAL_ASCENDING, Weirdness.HIGH_SLICE_NORMAL_DESCENDING),
        Weirdness.span(Weirdness.HIGH_SLICE_VARIANT_ASCENDING, Weirdness.HIGH_SLICE_VARIANT_DESCENDING));

    private static final Climate.Parameter LAND = Continentalness.span(Continentalness.COAST, Continentalness.FAR_INLAND);
    private static final Climate.Parameter SHORE = Continentalness.span(Continentalness.COAST, Continentalness.NEAR_INLAND);
    private static final Climate.Parameter HEARTLAND = Continentalness.span(Continentalness.MID_INLAND, Continentalness.FAR_INLAND);

    private static final Climate.Parameter COLD = Temperature.span(Temperature.ICY, Temperature.COOL);
    private static final Climate.Parameter MILD = Temperature.span(Temperature.NEUTRAL, Temperature.HOT);

    public DarklandsRegion(ResourceLocation id, int weight) {
        super(id, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        Climates climates = new Climates(mapper);
        addSeas(climates);
        addRivers(climates);
        addCaves(climates);
        addLand(climates);
    }

    private static void addSeas(Climates climates) {
        sea(climates, Temperature.ICY, Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
        sea(climates, Temperature.COOL, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN);
        sea(climates, Temperature.NEUTRAL, Biomes.OCEAN, Biomes.DEEP_OCEAN);
        sea(climates, Temperature.WARM, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN);
        sea(climates, Temperature.HOT, Biomes.WARM_OCEAN, Biomes.WARM_OCEAN);
    }

    private static void sea(Climates climates, Temperature temperature, ResourceKey<Biome> shallow, ResourceKey<Biome> deep) {
        climates.surface(temperature.parameter(), ANY, Continentalness.OCEAN.parameter(), ANY, List.of(ANY), shallow);
        climates.surface(temperature.parameter(), ANY,
            Continentalness.span(Continentalness.MUSHROOM_FIELDS, Continentalness.DEEP_OCEAN), ANY, List.of(ANY), deep);
    }

    private static void addRivers(Climates climates) {
        Climate.Parameter bed = Erosion.span(Erosion.EROSION_0, Erosion.EROSION_5);
        climates.surface(Temperature.FROZEN.parameter(), ANY, LAND, bed, VALLEY, Biomes.FROZEN_RIVER);
        climates.surface(Temperature.UNFROZEN.parameter(), ANY, LAND, bed, VALLEY, Biomes.RIVER);
    }

    private static void addCaves(Climates climates) {
        Climate.Parameter depth = Depth.UNDERGROUND.parameter();
        climates.add(ANY, Climate.Parameter.span(0.7F, 1.0F), ANY, ANY, depth, ANY, Biomes.LUSH_CAVES);
        climates.add(ANY, ANY, Climate.Parameter.span(0.8F, 1.0F), ANY, depth, ANY, Biomes.DRIPSTONE_CAVES);
        climates.add(ANY, ANY, ANY, Erosion.span(Erosion.EROSION_0, Erosion.EROSION_1), Climate.Parameter.point(1.1F), ANY,
            Biomes.DEEP_DARK);
    }

    /** The mountains stand where the terrain does, the hills around them, and the swamp fills the flat lowlands. */
    private static void addLand(Climates climates) {
        Climate.Parameter torn = Erosion.EROSION_0.parameter();
        Climate.Parameter rugged = Erosion.EROSION_1.parameter();
        Climate.Parameter rolling = Erosion.EROSION_2.parameter();
        Climate.Parameter gentle = Erosion.EROSION_3.parameter();
        Climate.Parameter even = Erosion.span(Erosion.EROSION_4, Erosion.EROSION_5);
        Climate.Parameter flat = Erosion.EROSION_6.parameter();

        for (List<Climate.Parameter> height : List.of(LOW, MIDDLE, HIGH)) {
            climates.surface(ANY, ANY, HEARTLAND, torn, height, ACBiomes.MOUNTAINS);
            climates.surface(ANY, ANY, SHORE, torn, height, ACBiomes.HILLS);
        }
        for (List<Climate.Parameter> height : List.of(MIDDLE, HIGH)) {
            climates.surface(ANY, ANY, HEARTLAND, rugged, height, ACBiomes.MOUNTAINS);
            climates.surface(ANY, ANY, SHORE, rugged, height, ACBiomes.HILLS);
        }
        climates.surface(ANY, ANY, LAND, rolling, HIGH, ACBiomes.HILLS);

        lowland(climates, rugged, LOW, ACBiomes.FOREST);
        for (List<Climate.Parameter> height : List.of(LOW, MIDDLE)) lowland(climates, rolling, height, ACBiomes.FOREST);
        for (List<Climate.Parameter> height : List.of(LOW, MIDDLE, HIGH)) lowland(climates, gentle, height, ACBiomes.FOREST);
        lowland(climates, even, LOW, ACBiomes.CORALIUM_INFESTED_SWAMP);
        for (List<Climate.Parameter> height : List.of(MIDDLE, HIGH)) lowland(climates, even, height, ACBiomes.FOREST);

        for (List<Climate.Parameter> height : List.of(VALLEY, LOW, MIDDLE)) {
            climates.surface(ANY, ANY, LAND, flat, height, ACBiomes.CORALIUM_INFESTED_SWAMP);
        }
        lowland(climates, flat, HIGH, ACBiomes.FOREST);
    }

    /** Dry land is open and wet land is overgrown. Where it is cold, less rain is enough for that. */
    private static void lowland(Climates climates, Climate.Parameter erosion, List<Climate.Parameter> height, ResourceKey<Biome> wet) {
        Climate.Parameter dry = Humidity.span(Humidity.ARID, Humidity.DRY);
        climates.surface(MILD, dry, LAND, erosion, height, ACBiomes.PLAINS);
        climates.surface(COLD, dry, LAND, erosion, height, ACBiomes.DARKLANDS);
        climates.surface(MILD, Humidity.NEUTRAL.parameter(), LAND, erosion, height, ACBiomes.DARKLANDS);
        climates.surface(COLD, Humidity.NEUTRAL.parameter(), LAND, erosion, height, ACBiomes.FOREST);
        climates.surface(ANY, Humidity.span(Humidity.WET, Humidity.HUMID), LAND, erosion, height, wet);
    }

    /** Gives climates to biomes. */
    private record Climates(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {

        /** As in the game, a biome of the surface reaches down to the bedrock where no cave biome is nearer. */
        void surface(Climate.Parameter temperature, Climate.Parameter humidity, Climate.Parameter continentalness,
                     Climate.Parameter erosion, List<Climate.Parameter> heights, ResourceKey<Biome> biome) {
            for (Climate.Parameter height : heights) {
                add(temperature, humidity, continentalness, erosion, Depth.SURFACE.parameter(), height, biome);
                add(temperature, humidity, continentalness, erosion, Depth.FLOOR.parameter(), height, biome);
            }
        }

        void add(Climate.Parameter temperature, Climate.Parameter humidity, Climate.Parameter continentalness,
                 Climate.Parameter erosion, Climate.Parameter depth, Climate.Parameter height, ResourceKey<Biome> biome) {
            mapper.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, depth, height, 0.0F), biome));
        }
    }
}
