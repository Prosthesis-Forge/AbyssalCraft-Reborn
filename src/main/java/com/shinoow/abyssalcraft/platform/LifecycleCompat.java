package com.shinoow.abyssalcraft.platform;

import java.util.function.Consumer;

import net.minecraft.server.MinecraftServer;

//? if forge {
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
*///?}

/** Runs work at the moments of the loader's life cycle. */
public final class LifecycleCompat {

    private LifecycleCompat() {}

    /** After every registry is filled, on the main thread. */
    public static void onSetup(IEventBus modBus, Runnable work) {
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(work));
    }

    /** Whenever a configuration file of the mod was read; {@code work} gets its specification. */
    public static void onConfigRead(IEventBus modBus, Consumer<Object> work) {
        modBus.addListener((ModConfigEvent.Loading event) -> work.accept(event.getConfig().getSpec()));
        modBus.addListener((ModConfigEvent.Reloading event) -> work.accept(event.getConfig().getSpec()));
    }

    public static void onServerStarted(Consumer<MinecraftServer> work) {
        EventBuses.game().addListener((ServerStartedEvent event) -> work.accept(event.getServer()));
    }
}
