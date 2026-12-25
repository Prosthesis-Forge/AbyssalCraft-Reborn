package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Locale;
import java.util.Optional;

/** Graveyards of three sizes. Every dimension buries its dead in its own way, see {@link GraveyardTheme}. */
final class Graveyards {

    /** How often a graveyard looks for level ground in its chunk. */
    private static final int ATTEMPTS = 8;
    /** How much the ground may rise or fall below a graveyard; the terrain closes the rest. */
    private static final int TOLERANCE = 3;

    /** Large graveyards have vaults or a shaft below them. */
    private enum Size {
        SMALL(3, 3), MEDIUM(2, 3), LARGE(2, 11);

        /** The number of templates in each dimension. */
        private final int variants;
        private final int sunkenLayers;

        Size(int variants, int sunkenLayers) {
            this.variants = variants;
            this.sunkenLayers = sunkenLayers;
        }

        String template(GraveyardTheme theme, RandomSource random) {
            return theme.folder() + "/" + name().toLowerCase(Locale.ROOT) + "_" + (1 + random.nextInt(variants));
        }
    }

    private Graveyards() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        if (!ACConfig.generateGraveyards.get()) return Optional.empty();
        RandomSource random = site.random();
        GraveyardTheme theme = GraveyardTheme.of(site.biome());
        // Where a large graveyard finds no room, a smaller one may.
        for (int size = random.nextInt(Size.values().length); size >= 0; size--) {
            Size chosen = Size.values()[size];
            Optional<Structure.GenerationStub> found = site.settle(chosen.template(theme, random), chosen.sunkenLayers, ATTEMPTS, TOLERANCE);
            if (found.isPresent()) return found;
        }
        return Optional.empty();
    }
}
