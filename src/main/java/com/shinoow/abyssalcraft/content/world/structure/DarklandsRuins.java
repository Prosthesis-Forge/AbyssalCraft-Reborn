package com.shinoow.abyssalcraft.content.world.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;

/** The small darkstone ruins. The Darklands have all of them, the vanilla biomes only shrines and ritual grounds. */
final class DarklandsRuins {

    private static final float CHANCE = 0.03F;

    /** A template, with its corner seen from the ground in its middle and the space that must be flat around it. */
    private record Ruin(String template, int x, int y, int z, int radius) {}

    private static final Ruin DARK_SHRINE = new Ruin("dark_shrine", -5, -3, -5, 5);
    private static final List<Ruin> SHRINES = List.of(
        new Ruin("circular_shrine", -6, -1, -6, 3), new Ruin("circular_shrine_columns", -5, 1, -5, 3),
        new Ruin("elevated_shrine", -4, 1, -4, 3), new Ruin("elevated_shrine_large", -5, 1, -5, 3), DARK_SHRINE);
    private static final List<Ruin> RITUAL_GROUNDS = List.of(
        new Ruin("ritual_grounds", -6, 1, -6, 3), new Ruin("ritual_grounds_columns", -5, 0, -5, 3));
    private static final List<Ruin> HOUSES = List.of(
        new Ruin("house_1", -3, 1, -4, 5), new Ruin("house_2", -6, 1, -6, 5));
    private static final List<Ruin> WILDERNESS = List.of(
        new Ruin("scion_1", -4, 1, -4, 3), new Ruin("scion_2", -3, 1, -3, 3),
        new Ruin("platform_1", -6, 0, -6, 6), new Ruin("platform_2", -3, 0, -3, 3));
    private static final List<Ruin> ALL = new ArrayList<>();

    static {
        List.of(SHRINES, RITUAL_GROUNDS, HOUSES, WILDERNESS).forEach(ALL::addAll);
    }

    private final StructureSite site;
    private final List<Ruin> ruins = new ArrayList<>();
    private final List<BlockPos> places = new ArrayList<>();

    private DarklandsRuins(StructureSite site) {
        this.site = site;
    }

    static Optional<Structure.GenerationStub> findInDarklands(StructureSite site) {
        if (!ACConfig.generateDarklandsStructures.get()) return Optional.empty();
        DarklandsRuins found = new DarklandsRuins(site);
        for (List<Ruin> group : List.of(SHRINES, RITUAL_GROUNDS, HOUSES, WILDERNESS, ALL)) found.tryOne(group);
        return found.build();
    }

    static Optional<Structure.GenerationStub> findInVanillaBiomes(StructureSite site) {
        if (!ACConfig.generateDarklandsStructures.get()) return Optional.empty();
        DarklandsRuins found = new DarklandsRuins(site);
        int shrineRate = ACConfig.darkShrineSpawnRate.get();
        if (found.roll(shrineRate)) found.tryOne(SHRINES);
        if (found.roll(ACConfig.darkRitualGroundsSpawnRate.get())) found.tryOne(RITUAL_GROUNDS);
        if (found.ruins.isEmpty() && found.roll(shrineRate)) found.tryOne(List.of(DARK_SHRINE));
        return found.build();
    }

    /** One chance in {@code rate}; no chance at all for 0. */
    private boolean roll(int rate) {
        return rate > 0 && site.random().nextInt(rate) == 0;
    }

    private void tryOne(List<Ruin> group) {
        if (site.random().nextFloat() >= CHANCE) return;
        Ruin ruin = group.get(site.random().nextInt(group.size()));
        BlockPos ground = site.anywhere();
        if (!site.isLevel(ground, ruin.radius(), 0)) return;
        ruins.add(ruin);
        places.add(ground);
    }

    private Optional<Structure.GenerationStub> build() {
        if (ruins.isEmpty()) return Optional.empty();
        BlockPos origin = places.get(0);
        return site.build(origin, Rotation.NONE, layout -> {
            for (int index = 0; index < ruins.size(); index++) {
                Ruin ruin = ruins.get(index);
                BlockPos offset = places.get(index).subtract(origin);
                layout.add("darklands/" + ruin.template(), offset.getX() + ruin.x(), offset.getY() + ruin.y(),
                    offset.getZ() + ruin.z());
            }
        });
    }
}
