package com.shinoow.abyssalcraft.content.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.content.world.ModWorldgen;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.core.Vec3i;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Spreads a structure as the configuration says: with one chance in a number of chunks, but never closer together
 * than a distance. The world is divided into squares that hold one structure at most.
 */
public final class ConfiguredSpread extends RandomSpreadStructurePlacement {

    public static final MapCodec<ConfiguredSpread> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Rule.CODEC.fieldOf("rule").forGetter(placement -> placement.rule),
        ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(placement -> placement.salt()),
        ExclusionZone.CODEC.optionalFieldOf("exclusion_zone").forGetter(placement -> placement.exclusionZone())
    ).apply(instance, ConfiguredSpread::new));

    /** How far a structure may move inside its square, in chunks. */
    private static final int PLAY = 3;

    /** The pairs of options that spread a structure. */
    public enum Rule implements StringRepresentable {
        GRAVEYARD("graveyard", () -> ACConfig.graveyardGenerationDistance.get(), () -> ACConfig.graveyardGenerationChance.get()),
        SHOGGOTH_LAIR("shoggoth_lair", () -> ACConfig.shoggothLairGenerationDistance.get(), () -> ACConfig.shoggothLairSpawnRate.get()),
        SHOGGOTH_LAIR_RIVER("shoggoth_lair_river", () -> ACConfig.shoggothLairGenerationDistance.get(),
            () -> ACConfig.shoggothLairSpawnRateRivers.get());

        static final Codec<Rule> CODEC = StringRepresentable.fromEnum(Rule::values);

        private final String name;
        private final Supplier<Integer> distance;
        private final Supplier<Integer> chunks;

        Rule(String name, Supplier<Integer> distance, Supplier<Integer> chunks) {
            this.name = name;
            this.distance = distance;
            this.chunks = chunks;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private final Rule rule;

    private ConfiguredSpread(Rule rule, int salt, Optional<ExclusionZone> exclusionZone) {
        super(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0F, salt, exclusionZone, 2, 1, RandomSpreadType.LINEAR);
        this.rule = rule;
    }

    @Override
    public int separation() {
        return (rule.distance.get() + 15) / 16;
    }

    @Override
    public int spacing() {
        return separation() + PLAY;
    }

    @Override
    public ChunkPos getPotentialStructureChunk(long seed, int x, int z) {
        int spacing = spacing();
        return chunkIn(square(seed, x, z, spacing), Math.floorDiv(x, spacing), Math.floorDiv(z, spacing), spacing);
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int x, int z) {
        int chunks = rule.chunks.get();
        if (chunks <= 0) return false;
        int spacing = spacing();
        WorldgenRandom random = square(state.getLevelSeed(), x, z, spacing);
        ChunkPos chosen = chunkIn(random, Math.floorDiv(x, spacing), Math.floorDiv(z, spacing), spacing);
        return chosen.equals(new ChunkPos(x, z)) && random.nextDouble() < chance(chunks, spacing);
    }

    /** The chance that at least one of the chunks of a square is chosen. */
    public static double chance(int chunks, int spacing) {
        return 1.0D - Math.pow(1.0D - 1.0D / chunks, spacing * spacing);
    }

    private WorldgenRandom square(long seed, int x, int z, int spacing) {
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureWithSalt(seed, Math.floorDiv(x, spacing), Math.floorDiv(z, spacing), salt());
        return random;
    }

    private static ChunkPos chunkIn(WorldgenRandom random, int squareX, int squareZ, int spacing) {
        return new ChunkPos(squareX * spacing + random.nextInt(PLAY), squareZ * spacing + random.nextInt(PLAY));
    }

    @Override
    public StructurePlacementType<?> type() {
        return ModWorldgen.CONFIGURED_SPREAD.get();
    }
}
