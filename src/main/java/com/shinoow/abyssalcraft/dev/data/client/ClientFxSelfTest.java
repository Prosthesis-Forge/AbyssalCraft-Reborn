package com.shinoow.abyssalcraft.dev.data.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shinoow.abyssalcraft.core.energy.client.EnergyEffects;
import com.shinoow.abyssalcraft.content.knowledge.client.PatchouliNecronomicon;
import com.shinoow.abyssalcraft.core.client.ClientFxConfig;
import com.shinoow.abyssalcraft.platform.client.ClientColorCompat;
import com.shinoow.abyssalcraft.platform.ConfigCompat;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualManifestCatalog;

import net.minecraft.core.BlockPos;

/** Checks the client colours, the line shader, the display options and the layouts that the client shows. */
public final class ClientFxSelfTest {

    private static final List<String> LINE_SHADER_ATTRIBUTES = List.of("Position", "UV0", "Color");

    private ClientFxSelfTest() {}

    public static void run() {
        com.shinoow.abyssalcraft.core.client.ClientInputContract.validate();
        com.shinoow.abyssalcraft.core.client.ClientVarsConsumers.ConsumerStats consumerStats =
            com.shinoow.abyssalcraft.core.client.ClientVarsConsumers.validate();
        require(consumerStats.defined() == 94 && consumerStats.consumed() == 94
            && consumerStats.blocked().isEmpty(), "clientvars consumer closure is incomplete: " + consumerStats);
        com.shinoow.abyssalcraft.core.ModInfo.LOGGER.info(
            "RR_CLIENT_HUD_GATE_OK overlays=2 keybinds=5 tabletAuthority=server");
        com.shinoow.abyssalcraft.core.ModInfo.LOGGER.info(
            "RR_CLIENTVARS_CONSUMER_GATE_OK defined={} consumed={} blocked={}",
            consumerStats.defined(), consumerStats.consumed(), consumerStats.blocked().size());
        validateClientFxConfigContract();
        validateClientVarsContract();
        require((ClientColorCompat.opaque(0x123456) & 0xFFFFFF) == 0x123456, "tint colors must keep their RGB value");
        requireResource("assets/abyssalcraft/textures/misc/coraliumblur.png");
        requireResource("assets/abyssalcraft/textures/misc/coraliumblur.png.mcmeta");
        validateLineShader();
        BlockPos streamEnd = new BlockPos(3, 0, 4);
        require(EnergyEffects.peStreamSampleCount(BlockPos.ZERO, streamEnd, 1) == 75
            && EnergyEffects.peStreamSampleCount(BlockPos.ZERO, streamEnd, 2) == 38
            && EnergyEffects.peStreamSampleCount(BlockPos.ZERO, streamEnd, 3) == 25,
            "PE stream no longer follows the legacy 15-samples-per-block density");

        for (RitualManifest manifest : RitualManifestCatalog.entries()) {
            require(manifest.offeringLayout().size() == RitualManifest.PEDESTAL_COUNT,
                "ritual " + manifest.id() + " no longer exposes an eight-slot ItemRitual display layout");
        }

        require(PatchouliNecronomicon.books().size() == 5, "there must be five Necronomicons");

        System.out.println("RR_CLIENT_FX_SELF_TEST_OK");
    }

    private static void validateLineShader() {
        String root = "assets/abyssalcraft/shaders/core/rendertype_line";
        JsonObject descriptor = requireJson(root + ".json");
        require("abyssalcraft:rendertype_line".equals(descriptor.get("vertex").getAsString())
            && "abyssalcraft:rendertype_line".equals(descriptor.get("fragment").getAsString()),
            "line shader programs are not namespaced correctly");
        JsonArray attributes = descriptor.getAsJsonArray("attributes");
        require(attributes.size() == LINE_SHADER_ATTRIBUTES.size(), "line shader vertex format changed");
        for (int index = 0; index < LINE_SHADER_ATTRIBUTES.size(); index++) {
            require(LINE_SHADER_ATTRIBUTES.get(index).equals(attributes.get(index).getAsString()),
                "line shader attribute order changed at " + index);
        }
        String vertex = read(root + ".vsh");
        String fragment = read(root + ".fsh");
        require(vertex.contains("ProjMat * ModelViewMat")
            && fragment.contains("vertexColor * ColorModulator")
            && !fragment.contains("lengthFade") && !fragment.contains("edgeFade"),
            "line shader lost its transform or solid color-gradient contract");
        System.out.println("RR_LINE_SHADER_SELF_TEST_OK attributes=3 solidGradient=1");
    }

    private static void validateClientFxConfigContract() {
        require(config("client.dark_realm_smoke_particles").equals(Boolean.TRUE),
            "darkRealmSmokeParticles default must be true");
        require(config("client.depths_helmet_overlay_opacity").equals(1.0D),
            "depthsHelmetOverlayOpacity default must be 1.0");
        require(config("mod_compat.hcdarkness_aw").equals(Boolean.TRUE), "hcdarkness_aw default must be true");
        require(config("mod_compat.hcdarkness_dl").equals(Boolean.TRUE), "hcdarkness_dl default must be true");
        require(config("mod_compat.hcdarkness_omt").equals(Boolean.TRUE), "hcdarkness_omt default must be true");
        require(config("mod_compat.hcdarkness_dr").equals(Boolean.TRUE), "hcdarkness_dr default must be true");

        require(ClientFxConfig.clampOpacity(0.0D) == 0.5F, "overlay opacity lower clamp changed");
        require(ClientFxConfig.clampOpacity(0.75D) == 0.75F, "overlay opacity pass-through changed");
        require(ClientFxConfig.clampOpacity(2.0D) == 1.0F, "overlay opacity upper clamp changed");
        require(ClientFxConfig.Dimension.ABYSSAL_WASTELAND.legacyMinimumLight() == 0.25F,
            "Abyssal Wasteland legacy light profile changed");
        require(ClientFxConfig.Dimension.DREADLANDS.legacyMinimumLight() == 0.35F,
            "Dreadlands legacy light profile changed");
        require(ClientFxConfig.Dimension.OMOTHOL.legacyMinimumLight() == 0.25F,
            "Omothol legacy light profile changed");
        require(ClientFxConfig.Dimension.DARK_REALM.legacyMinimumLight() == 0.10F,
            "Dark Realm legacy light profile changed");
        require(!mapped(ClientFxConfig.Dimension.ABYSSAL_WASTELAND, false, true, true, true, true),
            "hardcore darkness must be disabled when the compatibility mod is absent");
        for (ClientFxConfig.Dimension dimension : ClientFxConfig.Dimension.values()) {
            require(mapped(dimension, true,
                dimension == ClientFxConfig.Dimension.ABYSSAL_WASTELAND,
                dimension == ClientFxConfig.Dimension.DREADLANDS,
                dimension == ClientFxConfig.Dimension.OMOTHOL,
                dimension == ClientFxConfig.Dimension.DARK_REALM),
                "hardcore darkness config is not mapped to " + dimension);
        }
        require(ClientFxConfig.defaults(() -> true, () -> 1.0D,
            () -> true, () -> true, () -> true, () -> true), "client FX defaults changed");
    }

    private static Object config(String path) {
        return ConfigCompat.entries().stream().filter(entry -> entry.path().equals(path)).findFirst()
            .orElseThrow(() -> new IllegalStateException("RR client-fx config path is missing: " + path))
            .defaultValue();
    }

    private static boolean mapped(ClientFxConfig.Dimension dimension, boolean loaded,
                                  boolean wasteland, boolean dreadlands, boolean omothol, boolean darkRealm) {
        return ClientFxConfig.hardcoreDarkness(dimension, () -> loaded, () -> wasteland, () -> dreadlands,
            () -> omothol, () -> darkRealm);
    }

    private static JsonObject requireJson(String path) {
        return JsonParser.parseString(read(path)).getAsJsonObject();
    }

    private static void requireResource(String path) {
        try (InputStream stream = ClientFxSelfTest.class.getClassLoader().getResourceAsStream(path)) {
            require(stream != null, "missing resource " + path);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to close resource " + path, exception);
        }
    }

    private static String read(String path) {
        try (InputStream stream = ClientFxSelfTest.class.getClassLoader().getResourceAsStream(path)) {
            require(stream != null, "missing resource " + path);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read resource " + path, exception);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("RR client-fx self-test failed: " + message);
        }
    }

    /**
     * Validates {@code clientvars.json} against the complete {@link com.shinoow.abyssalcraft.core.client.hud.ClientVars}
     * contract: ensures all 94 fields (plus version) are present, parseable, and valid.
     */
    private static void validateClientVarsContract() {
        JsonObject clientvars = requireJson("assets/abyssalcraft/clientvars.json");
        require(clientvars.has("version"), "clientvars.json is missing version field");
        require(clientvars.get("version").getAsInt() == com.shinoow.abyssalcraft.core.client.hud.ClientVars.VERSION,
            "clientvars.json version mismatch");

        com.shinoow.abyssalcraft.core.client.hud.ClientVars.ContractStats stats =
            com.shinoow.abyssalcraft.core.client.hud.ClientVars.contractStats();
        require(stats.fields() == com.shinoow.abyssalcraft.core.client.hud.ClientVars.FIELD_COUNT,
            "ClientVars contract changed: expected " + com.shinoow.abyssalcraft.core.client.hud.ClientVars.FIELD_COUNT
            + " fields but found " + stats.fields());

        // Parse to trigger full validation (color decoding, range checks, etc.)
        com.shinoow.abyssalcraft.core.client.hud.ClientVars parsed =
            com.shinoow.abyssalcraft.core.client.hud.ClientVars.parse(clientvars);
        require(parsed.crystalColors().length == com.shinoow.abyssalcraft.core.client.hud.ClientVars.CRYSTAL_COLOR_COUNT,
            "crystalColors must contain exactly " + com.shinoow.abyssalcraft.core.client.hud.ClientVars.CRYSTAL_COLOR_COUNT
            + " entries");

        // Smoke-test a few getters
        parsed.abyssalWastelandR();
        parsed.color("darklandsGrassColor");
        parsed.crystalColor(0);
        parsed.asorahDeathColor();
    }
}
