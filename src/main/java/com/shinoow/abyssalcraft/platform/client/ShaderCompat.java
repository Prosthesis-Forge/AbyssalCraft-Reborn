package com.shinoow.abyssalcraft.platform.client;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//? if >=26.4 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
*///?} else if >=26.1 {
/*import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
*///?} else {
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.ShaderInstance;
import java.io.IOException;
//?}

//? if forge {
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

//? if neoforge && <26.1 {
/*import net.neoforged.neoforge.client.event.RegisterShadersEvent;
*///?}

/**
 * The shader programs of the mod, which draw skies, effects and the skins of some creatures. Every method that asks for one may return
 * nothing: the player can turn them off, a shader pack leaves them out, and a graphics card may refuse them. Whoever asks
 * then draws a picture instead.
 */
public final class ShaderCompat {

    public static final String BLACK_HOLE = "black_hole";
    /** A round area on the ground that fills up. The opacity of the colour says how far. */
    public static final String OMEN = "omen";
    /** The wall of a ball of darkness. The red of the colour says how far it has come. */
    public static final String DARKNESS = "darkness";
    /** A layer of fog over the ground. Its colour says how high the layer lies (red) and how far the fog has spread (green). */
    public static final String PLAGUE_FOG = "plague_fog";
    /** The skins; the files are in {@code shaders/include/skins}. */
    public static final String GHOST = "ghost";
    public static final String ANTIMATTER = "antimatter";
    public static final String SHADOW = "shadow";
    private static final List<String> SKINS = List.of(GHOST, ANTIMATTER, SHADOW);
    private static final String SKIN = "skin_";
    /** The dimensions with a sky of their own; the files are in {@code shaders/include/skies}. */
    private static final List<String> SKIES = List.of("abyssal_wasteland", "dreadlands", "omothol", "dark_realm");
    private static final String SKY = "sky_";
    private static final String PORTAL = "portal_";
    private static final String ELSEWHERE = PORTAL + "elsewhere";

    /** Programs that do not work, so that the log names each of them only once. */
    private static final Set<String> REFUSED = new HashSet<>();
    private static final Map<String, RenderType> EFFECTS = new HashMap<>();
    private static final Map<Skin, RenderType> WORN = new HashMap<>();

    private record Skin(String program, ResourceLocation texture) {}

    private ShaderCompat() {}

    /** The program for a portal to this dimension: it shows the sky of the other side. */
    public static String portal(@Nullable ResourceKey<Level> destination) {
        ResourceLocation id = destination == null ? null : ACRef.of(destination);
        return id != null && id.getNamespace().equals(ModInfo.MOD_ID) && SKIES.contains(id.getPath())
            ? PORTAL + id.getPath() : ELSEWHERE;
    }

    /** How to draw a square with one of the programs for things in the world. */
    @Nullable
    static RenderType effect(String name) {
        return isAvailable(name) ? EFFECTS.computeIfAbsent(name, ShaderCompat::createEffect) : null;
    }

    /** How to draw the body of a creature with one of the programs for skins, or null. */
    @Nullable
    public static RenderType skin(String program, ResourceLocation texture) {
        return isAvailable(SKIN + program) ? WORN.computeIfAbsent(new Skin(program, texture), ShaderCompat::createSkin) : null;
    }

    private static boolean isInUse() {
        return ACConfig.shaders.get() && !ShaderPacks.areInUse();
    }

    private static void refuse(String name, @Nullable Exception reason) {
        if (REFUSED.add(name)) {
            ModInfo.LOGGER.warn("The shader program {} does not work here; a picture takes its place", name, reason);
        }
    }

    //? if <26.1 {
    private static final Map<String, ShaderInstance> LOADED = new HashMap<>();

    public static void attach(IEventBus modBus) {
        modBus.addListener((RegisterShadersEvent event) -> {
            LOADED.clear();
            REFUSED.clear();
            for (String sky : SKIES) {
                load(event, SKY + sky);
                load(event, PORTAL + sky);
            }
            load(event, ELSEWHERE);
            load(event, BLACK_HOLE);
            load(event, OMEN);
            load(event, PLAGUE_FOG);
            load(event, DARKNESS);
            for (String skin : SKINS) load(event, SKIN + skin);
        });
    }

    private static void load(RegisterShadersEvent event, String name) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ACRef.id(name),
                name.startsWith(SKIN) ? DefaultVertexFormat.NEW_ENTITY : DefaultVertexFormat.POSITION_TEX_COLOR),
                program -> LOADED.put(name, program));
        } catch (IOException exception) {
            refuse(name, exception);
        }
    }

    private static boolean isAvailable(String name) {
        return isInUse() && LOADED.containsKey(name);
    }

    @Nullable
    public static ShaderInstance sky(String dimension) {
        return isInUse() ? LOADED.get(SKY + dimension) : null;
    }

    private static RenderType createEffect(String name) {
        return Shards.effect(name);
    }

    private static RenderType createSkin(Skin skin) {
        return Shards.skin(SKIN + skin.program, skin.texture);
    }

    /** Opens the parts of render types, which only their own kind may use. */
    private abstract static class Shards extends RenderStateShard {

        private Shards() {
            super("", () -> {}, () -> {});
        }

        static RenderType skin(String name, ResourceLocation texture) {
            return RenderType.create(ModInfo.MOD_ID + "_" + name, DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 1536, true, false, RenderType.CompositeState.builder()
                    .setShaderState(new ShaderStateShard(() -> LOADED.get(name))).setCullState(NO_CULL)
                    .setTextureState(new TextureStateShard(texture, false, false))
                    .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(true));
        }

        static RenderType effect(String name) {
            return RenderType.create(ModInfo.MOD_ID + "_" + name, DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS, 1536, false, false, RenderType.CompositeState.builder()
                    .setShaderState(new ShaderStateShard(() -> LOADED.get(name))).setCullState(NO_CULL)
                    .createCompositeState(false));
        }
    }
    //?} else {
    /*private static final Map<String, RenderPipeline> PIPELINES = new HashMap<>();

    /^* From 26.1 on the game compiles the programs when they are used for the first time. ^/
    public static void attach(IEventBus modBus) {}

    private static RenderPipeline pipeline(String name) {
        return PIPELINES.computeIfAbsent(name, ShaderCompat::describe);
    }
    *///?}

    //? if >=26.1 && <26.4 {
    /*private static RenderPipeline describe(String name) {
        if (name.startsWith(SKIN)) {
            return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(ACRef.id("pipeline/" + name))
                .withVertexShader(ACRef.id("core/skin"))
                .withFragmentShader(ACRef.id("core/" + name))
                .withSampler("Sampler0").withSampler("Sampler1").withSampler("Sampler2")
                .withCull(false)
                .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.QUADS)
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .build();
        }
        boolean sky = name.startsWith(SKY);
        RenderPipeline.Builder pipeline = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(ACRef.id("pipeline/" + name))
            .withVertexShader(ACRef.id(sky ? "core/sky" : "core/effect"))
            .withFragmentShader(ACRef.id("core/" + name))
            .withCull(sky)
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS);
        if (!sky) pipeline.withDepthStencilState(DepthStencilState.DEFAULT);
        return pipeline.build();
    }

    private static boolean isAvailable(String name) {
        if (!isInUse() || REFUSED.contains(name)) return false;
        if (RenderSystem.getDevice().precompilePipeline(pipeline(name)).isValid()) return true;
        refuse(name, null);
        return false;
    }

    @Nullable
    public static RenderPipeline sky(String dimension) {
        return isAvailable(SKY + dimension) ? pipeline(SKY + dimension) : null;
    }

    private static RenderType createEffect(String name) {
        return RenderType.create(ModInfo.MOD_ID + "_" + name, RenderSetup.builder(pipeline(name)).createRenderSetup());
    }

    private static RenderType createSkin(Skin skin) {
        return RenderType.create(ModInfo.MOD_ID + "_" + SKIN + skin.program, RenderSetup.builder(pipeline(SKIN + skin.program))
            .withTexture("Sampler0", skin.texture).useLightmap().useOverlay().affectsCrumbling()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup());
    }
    *///?}

    //? if >=26.4 {
    /*private static RenderPipeline describe(String name) {
        if (name.startsWith(SKIN)) {
            return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.LIGHTING)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1_SAMPLER2)
                .withLocation(ACRef.id("pipeline/" + name))
                .withVertexShader(ACRef.id("core/skin"))
                .withFragmentShader(ACRef.id("core/" + name))
                .withCull(false)
                .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(ColorTargetState.DEFAULT)
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .build();
        }
        boolean sky = name.startsWith(SKY);
        RenderPipeline.Builder pipeline = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withLocation(ACRef.id("pipeline/" + name))
            .withVertexShader(ACRef.id(sky ? "core/sky" : "core/effect"))
            .withFragmentShader(ACRef.id("core/" + name))
            .withCull(sky)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(ColorTargetState.DEFAULT);
        if (!sky) pipeline.withDepthStencilState(DepthStencilState.DEFAULT);
        return pipeline.build();
    }

    @Nullable
    private static CompiledRenderPipeline compiled(String name, RenderPassLayout.Subpass pass) {
        if (!isInUse() || REFUSED.contains(name)) return null;
        CompiledRenderPipeline program = RenderSystem.getCompiledPipelineNullable(pipeline(name), pass);
        if (program == null) refuse(name, null);
        return program;
    }

    private static boolean isAvailable(String name) {
        return compiled(name, RenderPassLayouts.COLOR_DEPTH.subpass(0)) != null;
    }

    @Nullable
    public static CompiledRenderPipeline sky(String dimension, RenderPass pass) {
        return compiled(SKY + dimension, pass.activeSubpass());
    }

    private static RenderType createEffect(String name) {
        return RenderType.create(ModInfo.MOD_ID + "_" + name, RenderSetup.nonOitBuilder(pipeline(name)).createRenderSetup());
    }

    private static RenderType createSkin(Skin skin) {
        return RenderType.create(ModInfo.MOD_ID + "_" + SKIN + skin.program, RenderSetup.nonOitBuilder(pipeline(SKIN + skin.program))
            .withTexture("Sampler0", skin.texture).useLightmap().useOverlay().affectsCrumbling()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup());
    }
    *///?}
}
