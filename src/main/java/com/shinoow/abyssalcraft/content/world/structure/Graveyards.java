package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;

/** Graveyards of three sizes. {@link GraveyardTheme} gives them the materials of their dimension. */
final class Graveyards {

    /** How often a graveyard looks for level ground in its chunk. */
    private static final int ATTEMPTS = 8;

    private Graveyards() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        if (!ACConfig.generateGraveyards.get()) return Optional.empty();
        return switch (site.random().nextInt(3)) {
            case 0 -> find(site, "graveyard/small", 2, 2);
            case 1 -> find(site, "graveyard/medium", 4, 5);
            default -> find(site, "graveyard/large", 6, 8);
        };
    }

    private static Optional<Structure.GenerationStub> find(StructureSite site, String template, int halfWidth, int halfLength) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos ground = site.anywhere();
            if (!site.isLevel(ground, halfWidth, halfLength, 3)) continue;
            return site.build(ground, Rotation.NONE, layout ->
                layout.add(template, -halfWidth, -1, -halfLength, Bedding.GROUND, 2));
        }
        return Optional.empty();
    }
}
