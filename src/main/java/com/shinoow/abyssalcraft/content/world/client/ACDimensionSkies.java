package com.shinoow.abyssalcraft.content.world.client;

import java.util.function.ToIntFunction;

import com.shinoow.abyssalcraft.core.client.hud.ClientVars;
import com.shinoow.abyssalcraft.core.client.hud.ClientVarsManager;
import com.shinoow.abyssalcraft.core.client.ClientFxConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.content.client.DimensionEffectsCompat;

/** Gives every dimension of the mod its fog and sky. */
public final class ACDimensionSkies {

    private ACDimensionSkies() {}

    /** Register every AC dimension's render effects. */
    public static void register(DimensionEffectsCompat.Effects sink) {
        // Abyssal Wasteland: overworld-style fog, no thick fog; tinted skybox.
        sink.register(ACRef.id("abyssal_wasteland"), new ACDimensionEffects(null, false,
            ACRef.id("textures/environment/abyssal_wasteland_sky.png"),
            tint(ClientVars::abyssalWastelandR, ClientVars::abyssalWastelandG, ClientVars::abyssalWastelandB),
            ClientFxConfig.Dimension.ABYSSAL_WASTELAND));
        // Dreadlands: constant dark-red fog + thick fog; tinted skybox.
        sink.register(ACRef.id("dreadlands"), new ACDimensionEffects(ACDimensionEffects.DREADLANDS_FOG, true,
            ACRef.id("textures/environment/dreadlands_sky.png"),
            tint(ClientVars::dreadlandsR, ClientVars::dreadlandsG, ClientVars::dreadlandsB),
            ClientFxConfig.Dimension.DREADLANDS));
        // Dark Realm: constant very-dark fog, no thick fog; reuses Omothol's skybox with its own tint.
        sink.register(ACRef.id("dark_realm"), new ACDimensionEffects(ACDimensionEffects.DARK_FOG, false,
            ACRef.id("textures/environment/omothol_sky.png"),
            tint(ClientVars::darkRealmR, ClientVars::darkRealmG, ClientVars::darkRealmB),
            ClientFxConfig.Dimension.DARK_REALM));
        // Omothol: constant very-dark fog + thick fog; tinted skybox.
        sink.register(ACRef.id("omothol"), new ACDimensionEffects(ACDimensionEffects.DARK_FOG, true,
            ACRef.id("textures/environment/omothol_sky.png"),
            tint(ClientVars::omotholR, ClientVars::omotholG, ClientVars::omotholB),
            ClientFxConfig.Dimension.OMOTHOL));
    }

    /** Build a live tint that reads the current {@link ClientVars} each frame (hot-reload friendly). */
    private static ACDimensionEffects.SkyTint tint(ToIntFunction<ClientVars> red,
                                                   ToIntFunction<ClientVars> green,
                                                   ToIntFunction<ClientVars> blue) {
        return new ACDimensionEffects.SkyTint() {
            @Override
            public int red() {
                return red.applyAsInt(ClientVarsManager.get());
            }

            @Override
            public int green() {
                return green.applyAsInt(ClientVarsManager.get());
            }

            @Override
            public int blue() {
                return blue.applyAsInt(ClientVarsManager.get());
            }
        };
    }
}
