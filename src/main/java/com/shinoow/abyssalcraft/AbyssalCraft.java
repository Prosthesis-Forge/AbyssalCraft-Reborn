package com.shinoow.abyssalcraft;

import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlock;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport;
import com.shinoow.abyssalcraft.content.creature.DungeonMobs;
import com.shinoow.abyssalcraft.platform.creature.DungeonMobCompat;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.energy.disruption.Disruptions;
import com.shinoow.abyssalcraft.content.energy.place.EnergyStructures;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeContent;
import com.shinoow.abyssalcraft.content.network.NetworkMessages;
import com.shinoow.abyssalcraft.content.ritual.Rituals;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.content.world.WorldRituals;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;

/** Puts the modules together. The loader starts {@link com.shinoow.abyssalcraft.platform.ModEntrypoint}, which calls this. */
public final class AbyssalCraft {

    private AbyssalCraft() {}

    /** Fills the mod's own registries, which need nothing from the game. */
    public static void init() {
        KnowledgeContent.bootstrap();
        Disruptions.bootstrap();
        EnergyStructures.bootstrap();
        Rituals.bootstrap();
        WorldRituals.bootstrap();
        DimensionTeleport.setAnchorBuilder(PortalAnchorBlock::build);
        Spells.bootstrap();
        NetworkMessages.register();
    }

    /** Runs once the items and blocks of all mods exist. */
    public static void setup() {
        ComplexConfig.reload();
        BaseBlocks.setFlammable();
        DungeonMobCompat.register(DungeonMobs.WEIGHTS);
        KnowledgeContent.bootstrapOfferings();
    }
}
