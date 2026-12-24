package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.core.client.particle.ACFadeParticle;
import com.shinoow.abyssalcraft.core.client.particle.PEStreamParticle;
import com.shinoow.abyssalcraft.content.energy.client.EnergyContainerScreen;
import com.shinoow.abyssalcraft.content.energy.client.EnergyDepositionerScreen;
import com.shinoow.abyssalcraft.core.client.particle.BlueFlameParticle;
import com.shinoow.abyssalcraft.content.machine.client.BrewingStandScreen;
import com.shinoow.abyssalcraft.content.machine.client.CrystallizerScreen;
import com.shinoow.abyssalcraft.content.machine.client.MaterializerScreen;
import com.shinoow.abyssalcraft.content.machine.client.ResearchTableScreen;
import com.shinoow.abyssalcraft.content.machine.client.RendingPedestalScreen;
import com.shinoow.abyssalcraft.content.machine.client.StateTransformerScreen;
import com.shinoow.abyssalcraft.content.machine.client.TransmutatorScreen;
import com.shinoow.abyssalcraft.content.machine.client.CrystalBagScreen;
import com.shinoow.abyssalcraft.content.ritual.client.BookOfManyFacesScreen;
import com.shinoow.abyssalcraft.content.transfer.client.SpiritTabletScreen;
import com.shinoow.abyssalcraft.content.spell.client.SpellbookScreen;
import com.shinoow.abyssalcraft.core.config.client.ACConfigScreen;
import com.shinoow.abyssalcraft.content.ritual.client.ClientRitualEffects;
import com.shinoow.abyssalcraft.core.client.hud.ClientVarsManager;
import com.shinoow.abyssalcraft.content.material.MaterialItems;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.material.CrystalClusterBlocks;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlockEntity;
import com.shinoow.abyssalcraft.content.world.portal.PortalBlocks;
import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStands;
import com.shinoow.abyssalcraft.content.machine.crystallizer.Crystallizers;
import com.shinoow.abyssalcraft.content.machine.materializer.Materializers;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTables;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformers;
import com.shinoow.abyssalcraft.content.machine.transmutator.Transmutators;
import com.shinoow.abyssalcraft.content.transfer.TransferContent;
import com.shinoow.abyssalcraft.dev.client.ClientTitleScreenSmoke;
import com.shinoow.abyssalcraft.platform.client.ClientColorCompat;
import com.shinoow.abyssalcraft.platform.client.ClientScreenCompat;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import com.shinoow.abyssalcraft.platform.client.ParticleCompat;
import com.shinoow.abyssalcraft.platform.client.ConfigScreenCompat;
import com.shinoow.abyssalcraft.client.input.ClientInputHandler;
import com.shinoow.abyssalcraft.core.registry.ModParticles;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagItems;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.content.equipment.client.DepthsHelmetOverlay;
import com.shinoow.abyssalcraft.content.transfer.client.SpiritTabletOverlay;
import com.shinoow.abyssalcraft.content.world.client.DarkRealmSmoke;
import com.shinoow.abyssalcraft.core.energy.client.EnergyMeter;

/** What the mod adds on the side of the player: screens, colours, overlays, particles and keys. */
public final class AbyssalCraftClient {

    private AbyssalCraftClient() {}

    /** Called once, before the loader asks for anything the client adds. */
    public static void init() {
        ConfigScreenCompat.register(ACConfigScreen::new);
        registerScreens();
        registerColors();
        registerOverlays();
        ClientInputHandler.register();
        ClientHooksCompat.queueClientTick(ClientRitualEffects::tick);
        DarkRealmSmoke.register();
        ClientTitleScreenSmoke.register();
    }

    private static void registerScreens() {
        ClientScreenCompat.queue(Materializers.MATERIALIZER_MENU, MaterializerScreen::new);
        ClientScreenCompat.queue(Crystallizers.CRYSTALLIZER_MENU, CrystallizerScreen::new);
        ClientScreenCompat.queue(Transmutators.TRANSMUTATOR_MENU, TransmutatorScreen::new);
        ClientScreenCompat.queue(ResearchTables.RESEARCH_TABLE_MENU, ResearchTableScreen::new);
        ClientScreenCompat.queue(BrewingStands.BREWING_STAND_MENU, BrewingStandScreen::new);
        ClientScreenCompat.queue(StateTransformers.STATE_TRANSFORMER_MENU, StateTransformerScreen::new);
        ClientScreenCompat.queue(RendingPedestals.RENDING_PEDESTAL_MENU, RendingPedestalScreen::new);
        ClientScreenCompat.queue(EnergyBlocks.ENERGY_CONTAINER_MENU, EnergyContainerScreen::new);
        ClientScreenCompat.queue(EnergyBlocks.ENERGY_DEPOSITIONER_MENU, EnergyDepositionerScreen::new);
        ClientScreenCompat.queue(CrystalBagItems.MENU, CrystalBagScreen::new);
        ClientScreenCompat.queue(TransferContent.SPIRIT_TABLET_MENU, SpiritTabletScreen::new);
        ClientScreenCompat.queue(Spells.SPELLBOOK_MENU, SpellbookScreen::new);
        ClientScreenCompat.queue(RitualItems.BOOK_OF_MANY_FACES_MENU, BookOfManyFacesScreen::new);
    }

    /** Crystals share one grey texture; each element colours it. */
    private static void registerColors() {
        for (int i = 0; i < MaterialItems.CRYSTAL_ELEMENTS.length; i++) {
            int colorIndex = i;
            ClientColorCompat.queueDynamic(() -> ClientVarsManager.get().crystalColor(colorIndex),
                MaterialItems.CRYSTALS.get(i), MaterialItems.CRYSTAL_SHARDS.get(i), MaterialItems.CRYSTAL_FRAGMENTS.get(i),
                CrystalClusterBlocks.CLUSTERS.get(i));
            ClientColorCompat.queueDynamicBlocks(() -> ClientVarsManager.get().crystalColor(colorIndex),
                CrystalClusterBlocks.CLUSTERS.get(i));
        }
        for (int i = 0; i < MaterialItems.MACHINE_COMPAT_ELEMENTS.length; i++) {
            int color = MaterialItems.MACHINE_COMPAT_COLORS[i];
            ClientColorCompat.queue(color, MaterialItems.MACHINE_COMPAT_CRYSTALS.get(i),
                MaterialItems.MACHINE_COMPAT_SHARDS.get(i), CrystalClusterBlocks.MACHINE_COMPAT_CLUSTERS.get(i));
            ClientColorCompat.queueBlocks(color, CrystalClusterBlocks.MACHINE_COMPAT_CLUSTERS.get(i));
        }
        ClientColorCompat.queue(0x910000, DecoBlocks.DREADLANDS_GRASS);
        ClientColorCompat.queueBlocks(0x910000, DecoBlocks.DREADLANDS_GRASS);
        ClientColorCompat.queueDynamicBlocks((state, level, pos, tintIndex) -> {
            if (tintIndex != 1 || level == null || pos == null) return 0xFFFFFF;
            return level.getBlockEntity(pos) instanceof PortalAnchorBlockEntity anchor
                ? anchor.getColor() & 0xFFFFFF : 0xFFFFFF;
        }, PortalBlocks.PORTAL_ANCHOR, PortalBlocks.UNCHAINED_PORTAL_ANCHOR);
    }

    public static void registerParticles(ParticleCompat.Providers providers) {
        providers.registerSpriteSet(ModParticles.ABYSSAL_FX.get(), ACFadeParticle.Provider::new);
        providers.registerSpriteSet(ModParticles.BLUE_FLAME.get(), BlueFlameParticle.Provider::new);
        providers.registerSpriteSet(ModParticles.PE_STREAM.get(), PEStreamParticle.Provider::new);
    }

    /** What is drawn over the game, in this order. */
    private static void registerOverlays() {
        ClientHooksCompat.queueReloadListener(ClientVarsManager.instance());
        EnergyMeter.register();
        SpiritTabletOverlay.register();
        DepthsHelmetOverlay.register();
    }
}
