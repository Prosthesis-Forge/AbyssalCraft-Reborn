package com.shinoow.abyssalcraft.core.client.hud;

import java.io.BufferedReader;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.shinoow.abyssalcraft.platform.ACRef;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/** Reads the client colours from clientvars.json whenever resources load. */
public final class ClientVarsManager implements ResourceManagerReloadListener {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation FILE = ACRef.id("clientvars.json");
    private static final ClientVarsManager INSTANCE = new ClientVarsManager();

    private final AtomicReference<ClientVars> current = new AtomicReference<>(new ClientVars());

    private ClientVarsManager() {}

    public static ClientVarsManager instance() {
        return INSTANCE;
    }

    /** The current client vars (never {@code null}; defaults until loaded). */
    public static ClientVars get() {
        return INSTANCE.current.get();
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        manager.getResource(FILE).ifPresent(resource -> {
            try (BufferedReader reader = resource.openAsReader()) {
                ClientVars parsed = ClientVars.parse(JsonParser.parseReader(reader).getAsJsonObject());
                current.set(parsed);
                if (Minecraft.getInstance().level != null) {
                    Minecraft.getInstance().level.clearTintCaches();
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load clientvars.json, keeping defaults", e);
            }
        });
    }
}
