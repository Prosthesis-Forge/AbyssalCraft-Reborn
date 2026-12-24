package com.shinoow.abyssalcraft.api;

import net.minecraft.resources.ResourceLocation;

/** A plugin of another mod, declared as a Java service. */
public interface IACPlugin {

    int API_VERSION = 1;

    /** The name of the plugin, which no other plugin may have. */
    ResourceLocation id();

    /** The version of this interface that the plugin was made for. */
    default int apiVersion() {
        return API_VERSION;
    }

    /** Registers creatures. The game asks once, when the first server starts. */
    void register(ACPluginContext context);
}
