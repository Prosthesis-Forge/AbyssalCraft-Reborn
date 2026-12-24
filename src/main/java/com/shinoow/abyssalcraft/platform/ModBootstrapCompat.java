package com.shinoow.abyssalcraft.platform;

import com.shinoow.abyssalcraft.core.AbyssalCraft;
import com.shinoow.abyssalcraft.client.ACClientSetup;
import com.shinoow.abyssalcraft.client.ClientItemProperties;
import com.shinoow.abyssalcraft.core.client.hud.ACHud;
import com.shinoow.abyssalcraft.client.render.ACEntityRenderers;
import com.shinoow.abyssalcraft.content.world.client.ACDimensionSkies;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.dev.data.ACDataGenerators;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.content.network.NetworkMessages;
import com.shinoow.abyssalcraft.content.ModRegistries;
import com.shinoow.abyssalcraft.platform.client.ClientColorCompat;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import com.shinoow.abyssalcraft.platform.client.ClientItemPropertiesCompat;
import com.shinoow.abyssalcraft.platform.client.ClientScreenCompat;
import com.shinoow.abyssalcraft.platform.client.ConfigScreenCompat;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.LineRenderCompat;
import com.shinoow.abyssalcraft.platform.client.ParticleCompat;
import com.shinoow.abyssalcraft.platform.compat.IMCCompat;
import com.shinoow.abyssalcraft.platform.creature.EntityAttributeCompat;
import com.shinoow.abyssalcraft.platform.creature.SpawnCandidateCompat;
import com.shinoow.abyssalcraft.platform.creature.SpawnPlacementCompat;
import com.shinoow.abyssalcraft.platform.datagen.DataGenCompat;
import com.shinoow.abyssalcraft.platform.dev.CommandCompat;
import com.shinoow.abyssalcraft.platform.dev.EntityCatalogValidationCompat;
import com.shinoow.abyssalcraft.platform.dev.WorldgenServerValidationCompat;
import com.shinoow.abyssalcraft.platform.equipment.EnchantmentCompat;
import com.shinoow.abyssalcraft.platform.equipment.client.ArmorClientCompat;
import com.shinoow.abyssalcraft.platform.hooks.GameHooksCompat;
import com.shinoow.abyssalcraft.platform.knowledge.KnowledgeSetupCompat;
import com.shinoow.abyssalcraft.platform.knowledge.PlayerDataCompat;
import com.shinoow.abyssalcraft.platform.machine.content.MachineCapabilityCompat;
import com.shinoow.abyssalcraft.platform.machine.content.MenuHostCapabilityCompat;
import com.shinoow.abyssalcraft.platform.plague.PotionBrewingCompat;
import com.shinoow.abyssalcraft.platform.ritual.RitualTaskCompat;
import com.shinoow.abyssalcraft.platform.transfer.ItemTransferAttachmentCompat;
import com.shinoow.abyssalcraft.platform.world.DarklandsWorldgenCompat;
import com.shinoow.abyssalcraft.platform.world.DimensionLoadingCompat;
import com.shinoow.abyssalcraft.platform.world.LiquidAntimatterCompat;
import com.shinoow.abyssalcraft.platform.world.LiquidCoraliumCompat;
import com.shinoow.abyssalcraft.platform.world.client.DimensionEffectsCompat;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
*///?}

/** Loader-owned mod entry point and lifecycle wiring. */
@Mod(AbyssalCraft.MODID)
public final class ModBootstrapCompat {

    //? if forge {
    @SuppressWarnings("removal")
    public ModBootstrapCompat() {
        init(FMLJavaModLoadingContext.get().getModEventBus());
    }
    //?} else {
    /*public ModBootstrapCompat(IEventBus modBus) {
        init(modBus);
    }
    *///?}

    private void init(IEventBus modBus) {
        AbyssalCraft.LOGGER.info("AbyssalCraft ({}) starting up", AbyssalCraft.MODID);
        ACConfig.register();
        ModRegistries.ALL.forEach(registrar -> registrar.attach(modBus));
        com.shinoow.abyssalcraft.content.knowledge.KnowledgeContent.bootstrap();
        KnowledgeSetupCompat.attach(modBus);
        PotionBrewingCompat.attach(modBus);
        MachineCapabilityCompat.attach(modBus);
        MenuHostCapabilityCompat.attach(modBus);
        ItemTransferAttachmentCompat.attach(modBus);
        LiquidCoraliumCompat.attach(modBus);
        LiquidAntimatterCompat.attach(modBus);
        DarklandsWorldgenCompat.attach(modBus);
        DimensionLoadingCompat.attach();
        EntityAttributeCompat.attach(modBus);
        SpawnPlacementCompat.attach(modBus);
        NetworkMessages.register();
        ACNetwork.bootstrap(modBus);
        PlayerDataCompat.bootstrap(modBus);
        EnchantmentCompat.bootstrap(modBus);
        GameHooksCompat.attach();
        IMCCompat.attach(modBus);
        SpawnCandidateCompat.attach();
        EntityCatalogValidationCompat.attach();
        WorldgenServerValidationCompat.attach();
        RitualTaskCompat.attach();
        com.shinoow.abyssalcraft.content.energy.disruption.Disruptions.bootstrap();
        com.shinoow.abyssalcraft.content.energy.place.EnergyStructures.bootstrap();
        com.shinoow.abyssalcraft.content.ritual.Rituals.bootstrap();
        com.shinoow.abyssalcraft.content.spell.Spells.bootstrap();
        CommandCompat.attach();
        DataGenCompat.register(modBus, ACDataGenerators::gather);
        SideExecutor.runWhenClient(() -> () -> {
            ACClientSetup.registerScreens();
            ConfigScreenCompat.register(ACClientSetup::createConfigScreen);
            ClientItemPropertiesCompat.attach(modBus, ClientItemProperties::register);
            ClientScreenCompat.attach(modBus, ACClientSetup::validateR2GateScreens);
            ACClientSetup.registerItemColors();
            ClientColorCompat.attach(modBus);
            ArmorClientCompat.attach(modBus);
            EntityRendererCompat.attach(modBus, ACEntityRenderers::registerRenderers,
                ACEntityRenderers::registerLayers, ACEntityRenderers::registerPlayerLayers);
            DimensionEffectsCompat.attach(modBus, ACDimensionSkies::register);
            ParticleCompat.attach(modBus, ACClientSetup::registerParticles);
            ACHud.register();
            ACClientSetup.registerClientTicks();
            LineRenderCompat.attach(modBus);
            ClientHooksCompat.attach(modBus);
        });
    }
}