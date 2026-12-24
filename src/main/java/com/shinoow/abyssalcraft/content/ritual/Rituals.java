package com.shinoow.abyssalcraft.content.ritual;

import java.util.Map;

import com.shinoow.abyssalcraft.content.knowledge.NecronomiconActions;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualBehaviors;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualManifestCatalog;
import com.shinoow.abyssalcraft.core.knowledge.Milestones;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.ritual.ManifestRitual;
import com.shinoow.abyssalcraft.core.ritual.RitualBehaviorRegistry;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest;
import com.shinoow.abyssalcraft.core.ritual.RitualRegistry;

import net.minecraft.sounds.SoundSource;

/** Registers the rituals, what they do, and the two ways a Necronomicon works on an altar. */
public final class Rituals {

    private Rituals() {}

    public static void bootstrap() {
        RitualBehaviors.bootstrap(RitualBehaviorRegistry.instance());
        RitualRegistry registry = RitualRegistry.instance();
        for (RitualManifest manifest : RitualManifestCatalog.entries()) {
            if (!registry.register(new ManifestRitual(manifest))
                && registry.getRitualById(manifest.id()) == null) {
                throw new IllegalStateException("Failed to register ritual " + manifest.id());
            }
        }
        NecronomiconActions.register("create_altar",
            (player, level, pos, bookType) -> RitualAltarFormation.canCreate(level, pos, bookType),
            (player, level, pos, bookType, hand) -> {
                RitualAltarFormation.create(level, pos);
                Milestones.ALTAR_BUILT.trigger(player, Map.of());
                level.playSound(null, pos, ModSounds.event("remnant.scream"), SoundSource.PLAYERS, 3.0F, 1.0F);
            });
        NecronomiconActions.register("ritual",
            (player, level, pos, bookType) -> level.getBlockEntity(pos) instanceof RitualAltarBlockEntity,
            (player, level, pos, bookType, hand) ->
                ((RitualAltarBlockEntity) level.getBlockEntity(pos)).tryRitual(level, pos, player, hand));
    }
}
