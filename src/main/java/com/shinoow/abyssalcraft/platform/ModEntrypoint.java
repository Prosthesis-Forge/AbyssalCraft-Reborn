package com.shinoow.abyssalcraft.platform;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.client.AbyssalCraftClient;
import com.shinoow.abyssalcraft.client.ClientItemProperties;
import com.shinoow.abyssalcraft.client.render.ACEntityRenderers;
import com.shinoow.abyssalcraft.content.ModRegistries;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPageManifest;
import com.shinoow.abyssalcraft.content.world.client.ACDimensionSkies;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.dev.data.ACDataGenerators;
import com.shinoow.abyssalcraft.platform.client.ClientColorCompat;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import com.shinoow.abyssalcraft.platform.client.ClientItemPropertiesCompat;
import com.shinoow.abyssalcraft.platform.client.ClientScreenCompat;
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
import com.shinoow.abyssalcraft.platform.fluid.ModFluid;
import com.shinoow.abyssalcraft.platform.hooks.GameHooksCompat;
import com.shinoow.abyssalcraft.platform.knowledge.PlayerDataCompat;
import com.shinoow.abyssalcraft.platform.machine.content.MachineCapabilityCompat;
import com.shinoow.abyssalcraft.platform.machine.content.MenuHostCapabilityCompat;
import com.shinoow.abyssalcraft.platform.plague.PotionBrewingCompat;
import com.shinoow.abyssalcraft.platform.ritual.RitualTaskCompat;
import com.shinoow.abyssalcraft.platform.transfer.ItemTransferAttachmentCompat;
import com.shinoow.abyssalcraft.platform.world.DimensionLoadingCompat;
import com.shinoow.abyssalcraft.platform.world.content.DarklandsWorldgenCompat;
import com.shinoow.abyssalcraft.platform.world.content.client.DimensionEffectsCompat;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
*///?}

/** Where the loader starts the mod. It connects everything that needs an event of the loader. */
@Mod(ModInfo.MOD_ID)
public final class ModEntrypoint {

    //? if forge {
    public ModEntrypoint() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    //?} else {
    /*public ModEntrypoint(IEventBus modBus) {
    *///?}
        ACConfig.register();
        LifecycleCompat.onConfigRead(modBus, ACConfig::onRead);
        ModFluids.bootstrap();
        ModRegistries.ALL.forEach(registrar -> registrar.attach(modBus));
        AbyssalCraft.init();
        LifecycleCompat.onSetup(modBus, AbyssalCraft::setup);
        LifecycleCompat.onServerStarted(server -> NecronomiconPageManifest.bootstrap(server.registryAccess()));
        PotionBrewingCompat.attach(modBus);
        MachineCapabilityCompat.attach(modBus);
        MenuHostCapabilityCompat.attach(modBus);
        ItemTransferAttachmentCompat.attach(modBus);
        //? if neoforge {
        /*ModFluid.attach(modBus);
        *///?}
        DarklandsWorldgenCompat.attach(modBus);
        DimensionLoadingCompat.attach();
        EntityAttributeCompat.attach(modBus);
        SpawnPlacementCompat.attach(modBus);
        ACNetwork.bootstrap(modBus);
        PlayerDataCompat.bootstrap(modBus);
        EnchantmentCompat.bootstrap(modBus);
        GameHooksCompat.attach();
        IMCCompat.attach(modBus);
        SpawnCandidateCompat.attach();
        EntityCatalogValidationCompat.attach();
        WorldgenServerValidationCompat.attach();
        RitualTaskCompat.attach();
        CommandCompat.attach();
        DataGenCompat.register(modBus, ACDataGenerators::gather);
        if (Platform.isPhysicalClient()) {
            AbyssalCraftClient.init();
            ClientItemPropertiesCompat.attach(modBus, ClientItemProperties::register);
            ClientScreenCompat.attach(modBus);
            ClientColorCompat.attach(modBus);
            ArmorClientCompat.attach(modBus);
            EntityRendererCompat.attach(modBus, ACEntityRenderers::registerRenderers,
                ACEntityRenderers::registerLayers, ACEntityRenderers::registerPlayerLayers);
            DimensionEffectsCompat.attach(modBus, ACDimensionSkies::register);
            ParticleCompat.attach(modBus, AbyssalCraftClient::registerParticles);
            LineRenderCompat.attach(modBus);
            ClientHooksCompat.attach(modBus);
        }
    }
}
