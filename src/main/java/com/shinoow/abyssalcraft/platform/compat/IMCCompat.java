package com.shinoow.abyssalcraft.platform.compat;

//? if forge {
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.event.lifecycle.InterModProcessEvent;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
*///?}

import com.shinoow.abyssalcraft.api.ACPluginRegistry;
import com.shinoow.abyssalcraft.platform.EventBuses;

/** Starts the plugin interface; on Forge other mods may also send messages with the names of its registrations. */
public final class IMCCompat {

    private IMCCompat() {}

    public static void attach(IEventBus modBus) {
        ACPluginRegistry.discover();
        EventBuses.game().addListener((ServerAboutToStartEvent event) -> ACPluginRegistry.publish());
        //? if forge {
        modBus.addListener(IMCCompat::process);
        //?}
    }

    //? if forge {
    private static final Set<String> KEYS = Set.of(
        "shoggothFood", "addDreadPlagueImmunity", "addDreadPlagueCarrier",
        "addCoraliumPlagueImmunity", "addCoraliumPlagueCarrier");

    private static void process(InterModProcessEvent event) {
        event.getIMCStream().forEach(IMCCompat::accept);
    }

    private static void accept(InterModComms.IMCMessage message) {
        String key = message.method();
        if (!KEYS.contains(key)) {
            ModInfo.LOGGER.warn("Ignoring unknown message '{}' from {}", key, message.senderModId());
            return;
        }
        try {
            ResourceLocation id = entityId(message.messageSupplier().get());
            ACPluginRegistry.registerLegacy(key, id);
        } catch (RuntimeException error) {
            ModInfo.LOGGER.error("Invalid message '{}' from {}", key, message.senderModId(), error);
        }
    }

    private static ResourceLocation entityId(Object payload) {
        if (payload instanceof ResourceLocation id) {
            return id;
        }
        if (payload instanceof EntityType<?> type) {
            return BuiltInRegistries.ENTITY_TYPE.getKey(type);
        }
        if (payload instanceof String id) {
            return ACRef.parse(id);
        }
        throw new IllegalArgumentException("Expected EntityType, ResourceLocation, or namespaced String");
    }
    //?}
}
