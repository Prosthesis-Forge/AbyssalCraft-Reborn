package com.shinoow.abyssalcraft.client.render.block;

import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTables;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

/** Registers the block entities that are drawn by code: the research table and the pedestals that show their item. */
public final class ACBlockEntityRenderers {

    private ACBlockEntityRenderers() {}

    /** Register BlockEntity renderers for existing modern hosts. */
    public static void register(EntityRendererCompat.Renderers renderers) {
        renderers.registerBlockEntity(ResearchTables.RESEARCH_TABLE_BE.get(), ResearchTableRenderer::new);
        renderers.registerBlockEntity(RitualBlocks.RITUAL_ALTAR_BE.get(), RitualAltarRenderer::new);
        renderers.registerBlockEntity(RitualBlocks.RITUAL_PEDESTAL_BE.get(), RitualPedestalRenderer::new);
        renderers.registerBlockEntity(RendingPedestals.RENDING_PEDESTAL_BE.get(), RendingPedestalRenderer::new);
        renderers.registerBlockEntity(EnergyBlocks.ENERGY_PEDESTAL_BE.get(), EnergyPedestalRenderer::new);
        renderers.registerBlockEntity(EnergyBlocks.SACRIFICIAL_ALTAR_BE.get(), SacrificialAltarRenderer::new);
    }
}
