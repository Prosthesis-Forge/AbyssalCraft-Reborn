package com.shinoow.abyssalcraft.content.ritual;

import com.shinoow.abyssalcraft.core.ritual.ManifestRitual;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualManifestCatalog;
import com.shinoow.abyssalcraft.core.ritual.RitualRegistry;

/**
 * Mounts the source-derived 62-entry manifest into the runtime ritual registry in legacy order.
 */
public final class Rituals {

    private Rituals() {}

    public static void bootstrap() {
        RitualRegistry registry = RitualRegistry.instance();
        for (RitualManifest manifest : RitualManifestCatalog.entries()) {
            if (!registry.register(new ManifestRitual(manifest))
                && registry.getRitualById(manifest.id()) == null) {
                throw new IllegalStateException("Failed to register ritual " + manifest.id());
            }
        }
    }
}
