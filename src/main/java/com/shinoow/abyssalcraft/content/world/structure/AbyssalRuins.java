package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Optional;

/**
 * What stands of the towns in the Abyssal Wasteland, and what stood there before them. The sand has buried most of every
 * building.
 */
final class AbyssalRuins {

    /** How much the ground may rise or fall below a ruin; the terrain closes the rest. */
    private static final int TOLERANCE = 3;
    /** How often a ruin looks for level ground in its chunk. */
    private static final int ATTEMPTS = 3;

    /** @param buriedLayers how much of the template lies below the surface */
    private record Ruin(String template, int buriedLayers) {}

    private static final List<Ruin> RUINS = List.of(new Ruin("tower_1", 15), new Ruin("tower_2", 15), new Ruin("hall", 8),
        new Ruin("dome", 7), new Ruin("ship", 6), new Ruin("gate", 7),
        new Ruin("monolith", 9), new Ruin("tilted_temple", 11));

    private AbyssalRuins() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        if (!ACConfig.generateAbyssalWastelandRuins.get()) return Optional.empty();
        Ruin ruin = RUINS.get(site.random().nextInt(RUINS.size()));
        return site.settle("abyssal_ruins/" + ruin.template, ruin.buriedLayers, ATTEMPTS, TOLERANCE);
    }
}
