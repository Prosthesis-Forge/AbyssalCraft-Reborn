package com.shinoow.abyssalcraft.core.client;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;

/** The keys of the mod. A key only tells the server what the player wants; the server decides whether it happens. */
public final class KeyBindings {

    private static final String CATEGORY = "key.categories.abyssalcraft";
    private static final Map<KeyMapping, Consumer<Player>> ACTIONS = new LinkedHashMap<>();

    private KeyBindings() {}

    /** Adds a key, one of the constants of {@link InputConstants}, that works while no screen is open. */
    public static void add(String id, int key, Consumer<Player> action) {
        if (ACTIONS.isEmpty()) ClientHooksCompat.queueClientTick(KeyBindings::tick);
        KeyMapping mapping = new KeyMapping("key.abyssalcraft." + id, InputConstants.Type.KEYSYM, key, CATEGORY);
        ACTIONS.put(mapping, action);
        ClientHooksCompat.queueKeyMapping(mapping);
    }

    private static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;
        ACTIONS.forEach((mapping, action) -> {
            while (mapping.consumeClick()) action.accept(minecraft.player);
        });
    }
}
