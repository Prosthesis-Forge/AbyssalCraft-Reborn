package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Optional;

/** The darkstone ruins. The Darklands have all of them, the vanilla biomes only shrines and ritual grounds. */
final class DarklandsRuins {

    /** How much the ground may rise or fall below a ruin; the terrain closes the rest. */
    private static final int TOLERANCE = 3;
    /** How often a ruin looks for level ground in its chunk. */
    private static final int ATTEMPTS = 6;
    /** The part of the chunks in the vanilla biomes that count for the rates of the configuration. */
    private static final float CHANCE = 0.006F;

    /** A template with the middle of the ruin in its middle. Some of its layers lie below the surface. */
    private record Ruin(String template, int sunkenLayers) {}

    private static final Ruin BURIED_SHRINE = new Ruin("shrine/sunken", 8);
    private static final List<Ruin> SHRINES = List.of(BURIED_SHRINE, new Ruin("shrine/rotunda", 2),
        new Ruin("shrine/rotunda_fallen", 2), new Ruin("shrine/stepped", 2), new Ruin("shrine/wayside", 2),
        new Ruin("shrine/gate", 2));
    private static final List<Ruin> RITUAL_GROUNDS = List.of(new Ruin("ritual/monoliths", 2),
        new Ruin("ritual/theatre", 2), new Ruin("ritual/court", 2));
    private static final List<Ruin> HOUSES = List.of(new Ruin("house/cottage", 2), new Ruin("house/hermitage", 2),
        new Ruin("house/burnt", 2));
    private static final List<Ruin> WILDERNESS = List.of(new Ruin("wild/watchtower", 2),
        new Ruin("wild/watchtower_fallen", 2), new Ruin("wild/outcrop", 2), new Ruin("wild/camp", 1),
        new Ruin("wild/withered_tree", 1));
    private static final List<List<Ruin>> ALL = List.of(SHRINES, RITUAL_GROUNDS, HOUSES, WILDERNESS);

    private DarklandsRuins() {}

    static Optional<Structure.GenerationStub> findInDarklands(StructureSite site) {
        if (!ACConfig.generateDarklandsStructures.get()) return Optional.empty();
        return find(site, pick(site.random(), pick(site.random(), ALL)));
    }

    static Optional<Structure.GenerationStub> findInVanillaBiomes(StructureSite site) {
        if (!ACConfig.generateDarklandsStructures.get()) return Optional.empty();
        RandomSource random = site.random();
        int shrineRate = ACConfig.darkShrineSpawnRate.get();
        if (roll(random, shrineRate)) return find(site, pick(random, SHRINES));
        if (roll(random, ACConfig.darkRitualGroundsSpawnRate.get())) return find(site, pick(random, RITUAL_GROUNDS));
        return roll(random, shrineRate) ? find(site, BURIED_SHRINE) : Optional.empty();
    }

    /** One chance in {@code rate} for the chunks that count; no chance at all for 0. */
    private static boolean roll(RandomSource random, int rate) {
        return random.nextFloat() < CHANCE && rate > 0 && random.nextInt(rate) == 0;
    }

    private static <T> T pick(RandomSource random, List<T> choices) {
        return choices.get(random.nextInt(choices.size()));
    }

    private static Optional<Structure.GenerationStub> find(StructureSite site, Ruin ruin) {
        String template = "darklands/" + ruin.template();
        Vec3i size = site.sizeOf(template);
        int halfWidth = size.getX() / 2;
        int halfLength = size.getZ() / 2;
        Rotation rotation = Rotation.getRandom(site.random());
        boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos ground = site.anywhere();
            if (!site.isLevel(ground, turned ? halfLength : halfWidth, turned ? halfWidth : halfLength, TOLERANCE)) continue;
            return site.build(ground, rotation, layout -> layout.add(template, -halfWidth, 1 - ruin.sunkenLayers(),
                -halfLength, Bedding.GROUND, ruin.sunkenLayers()));
        }
        return Optional.empty();
    }
}
