package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.client.StarSpawnTentacles;
import com.shinoow.abyssalcraft.content.creature.client.VanillaLooks;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.client.EnergyContainerScreen;
import com.shinoow.abyssalcraft.content.energy.client.EnergyDepositionerScreen;
import com.shinoow.abyssalcraft.content.equipment.client.DepthsArmorShell;
import com.shinoow.abyssalcraft.content.equipment.client.DepthsHelmetOverlay;
import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;
import com.shinoow.abyssalcraft.content.guide.client.NecronomiconScreen;
import com.shinoow.abyssalcraft.content.knowledge.client.NecronomiconScreens;
import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagItems;
import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStands;
import com.shinoow.abyssalcraft.content.machine.client.BrewingStandScreen;
import com.shinoow.abyssalcraft.content.machine.client.CrystalBagScreen;
import com.shinoow.abyssalcraft.content.machine.client.MachineScreen;
import com.shinoow.abyssalcraft.content.machine.client.MaterializerScreen;
import com.shinoow.abyssalcraft.content.machine.client.RendingPedestalScreen;
import com.shinoow.abyssalcraft.content.machine.client.ResearchTableScreen;
import com.shinoow.abyssalcraft.content.machine.client.StateTransformerScreen;
import com.shinoow.abyssalcraft.content.machine.materializer.Materializers;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTables;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformers;
import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.content.ritual.client.BookOfManyFacesScreen;
import com.shinoow.abyssalcraft.content.ritual.client.ClientRitualEffects;
import com.shinoow.abyssalcraft.content.ritual.client.RitualKeys;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.content.spell.client.SpellbookScreen;
import com.shinoow.abyssalcraft.content.transfer.TransferContent;
import com.shinoow.abyssalcraft.content.transfer.client.SpiritTabletKeys;
import com.shinoow.abyssalcraft.content.transfer.client.SpiritTabletOverlay;
import com.shinoow.abyssalcraft.content.transfer.client.SpiritTabletScreen;
import com.shinoow.abyssalcraft.content.world.client.DarkRealmSmoke;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlockEntity;
import com.shinoow.abyssalcraft.content.world.portal.PortalBlocks;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.core.client.particle.EnergyParticle;
import com.shinoow.abyssalcraft.core.client.particle.SparkParticle;
import com.shinoow.abyssalcraft.core.client.render.Beams;
import com.shinoow.abyssalcraft.core.config.client.ACConfigScreen;
import com.shinoow.abyssalcraft.core.energy.client.EnergyMeter;
import com.shinoow.abyssalcraft.core.knowledge.client.HiddenNames;
import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.registry.ModParticles;
import com.shinoow.abyssalcraft.dev.client.ClientTitleScreenSmoke;
import com.shinoow.abyssalcraft.dev.client.Gallery;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import com.shinoow.abyssalcraft.platform.client.ClientScreenCompat;
import com.shinoow.abyssalcraft.platform.client.ConfigScreenCompat;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.ParticleCompat;
import com.shinoow.abyssalcraft.platform.client.TintCompat;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/** What the mod adds on the side of the player: screens, colours, overlays, particles and keys. */
public final class AbyssalCraftClient {

    private static final int DREADLANDS_GRASS = 0x910000;

    private AbyssalCraftClient() {}

    /** Called once, before the loader asks for anything the client adds. */
    public static void init() {
        ConfigScreenCompat.register(ACConfigScreen::new);
        registerScreens();
        registerColors();
        ClientItemProperties.queue();
        registerOverlays();
        RitualKeys.register();
        SpiritTabletKeys.register();
        ClientHooksCompat.queueClientTick(ClientRitualEffects::tick);
        ClientHooksCompat.queueWorldDrawing(Beams::draw);
        EntityRendererCompat.queueOnPlayerHeads(StarSpawnTentacles::draw);
        VanillaLooks.queueVeils();
        DepthsArmorShell.register();
        DarkRealmSmoke.register();
        HiddenNames.register();
        NecronomiconScreens.openWith(bookType -> NecronomiconScreen.open(NecronomiconBook.values()[bookType]));
        ClientTitleScreenSmoke.register();
        Gallery.register();
    }

    private static void registerScreens() {
        ClientScreenCompat.queue(Materializers.MATERIALIZER_MENU, MaterializerScreen::new);
        for (Machine machine : Machines.ALL) ClientScreenCompat.queue(machine.menu(), MachineScreen::new);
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
        ClientHooksCompat.queueReloadListener("colors", (ResourceManagerReloadListener) ClientColors::load);
        for (Crystals.Element element : Crystals.ELEMENTS) {
            String color = "crystals/" + element.name();
            TintCompat.queueItems(() -> ClientColors.current().get(color),
                element.crystal(), element.shard(), element.fragment(), element.cluster());
            TintCompat.queueBlocks(0, (level, pos) -> ClientColors.current().get(color), element.cluster());
        }
        TintCompat.queueItems(() -> DREADLANDS_GRASS, DecoBlocks.DREADLANDS_GRASS);
        TintCompat.queueBlocks(0, (level, pos) -> DREADLANDS_GRASS, DecoBlocks.DREADLANDS_GRASS);
        TintCompat.queueBlocks(1, (level, pos) -> level != null && pos != null
            && level.getBlockEntity(pos) instanceof PortalAnchorBlockEntity anchor ? anchor.color() : 0xFFFFFF,
            PortalBlocks.PORTAL_ANCHOR, PortalBlocks.UNCHAINED_PORTAL_ANCHOR);
    }

    public static void registerParticles(ParticleCompat.Drawings drawings) {
        drawings.register(ModParticles.ABYSSAL_FX.get(), SparkParticle::new);
        drawings.flame(ModParticles.BLUE_FLAME.get());
        drawings.register(ModParticles.PE_STREAM.get(), EnergyParticle::new);
    }

    /** What is drawn over the game, in this order. */
    private static void registerOverlays() {
        EnergyMeter.register();
        SpiritTabletOverlay.register();
        DepthsHelmetOverlay.register();
    }
}
