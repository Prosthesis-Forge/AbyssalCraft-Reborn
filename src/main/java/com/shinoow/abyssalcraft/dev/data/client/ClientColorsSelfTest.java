package com.shinoow.abyssalcraft.dev.data.client;

import java.util.List;

import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.dev.data.ResourceFiles;

/** Checks that {@code clientvars.json} gives every colour that the client asks for. */
public final class ClientColorsSelfTest {

    private ClientColorsSelfTest() {}

    public static void run() {
        ClientColors colors = ClientColors.of(ResourceFiles.assetJson("clientvars.json"));
        Crystals.ELEMENTS.forEach(element -> require(colors, "crystals/" + element.name()));
        List.of("abyssal_wasteland", "dreadlands", "omothol", "dark_realm").forEach(dimension -> require(colors, "skies/" + dimension));
        List.of("asorah_death", "jzahar_death", "implosion").forEach(light -> require(colors, "lights/" + light));
        List.of("grass", "foliage", "water").forEach(channel -> require(colors, "biomes/darklands/" + channel));
    }

    private static void require(ClientColors colors, String path) {
        if (colors.find(path) == ClientColors.NONE) throw new IllegalStateException("clientvars.json lacks " + path);
    }
}
