package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

//? if forge {
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
*///?}

//? if >=26.4 {
/*import net.neoforged.neoforge.client.event.RenderHudEvent;
*///?} else if >=1.21 {
/*import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
*///?}

//? if >=26.1 {
/*import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
*///?} else if >=1.21 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
//?}

/**
 * Registers HUD overlays, resource reload listeners, key mappings and client ticks. Forge and NeoForge differ in
 * how an overlay is registered and drawn; {@link HudRenderer} hides that.
 */
public final class ClientHooksCompat {

    /** A version-neutral HUD overlay: draws over the game. */
    @FunctionalInterface
    public interface HudRenderer {
        void render(Canvas canvas);
    }

    /** Draws in the world, on a canvas that starts at the origin of the world. */
    @FunctionalInterface
    public interface WorldRenderer {
        void render(WorldCanvas canvas, float partialTick);
    }

    private record Overlay(String id, HudRenderer renderer) {}

    //? if >=26.1 {
    /*private static final KeyMapping.Category KEYS = new KeyMapping.Category(ACRef.id("keys"));
    *///?} else {
    private static final String KEYS = "key.categories.abyssalcraft";
    //?}

    private static final List<Overlay> OVERLAYS = new ArrayList<>();
    private static final List<WorldRenderer> WORLD_DRAWINGS = new ArrayList<>();
    private static final Map<String, PreparableReloadListener> RELOAD_LISTENERS = new LinkedHashMap<>();
    private static final List<Runnable> CLIENT_TICKS = new ArrayList<>();
    private static final List<BiConsumer<ItemStack, List<Component>>> TOOLTIPS = new ArrayList<>();
    private static final List<KeyMapping> KEY_MAPPINGS = new ArrayList<>();

    private ClientHooksCompat() {}

    /** Queue a HUD overlay (client-side, before {@link #attach}). */
    public static void queueOverlay(String id, HudRenderer renderer) {
        OVERLAYS.add(new Overlay(id, renderer));
    }

    /** Queue something that is drawn in the world and belongs to no entity or block. */
    public static void queueWorldDrawing(WorldRenderer renderer) {
        WORLD_DRAWINGS.add(renderer);
    }

    /** Queue a client resource-reload listener (client-side, before {@link #attach}). */
    public static void queueReloadListener(String id, PreparableReloadListener listener) {
        RELOAD_LISTENERS.put(id, listener);
    }

    /** Queue work that runs once after each client game tick. */
    public static void queueClientTick(Runnable tick) {
        CLIENT_TICKS.add(tick);
    }

    /** Queue a change to the finished tooltip of every item. */
    public static void queueTooltip(BiConsumer<ItemStack, List<Component>> change) {
        TOOLTIPS.add(change);
    }

    /** A key of the keyboard, one of the constants of {@link InputConstants}, among the keys of the mod. */
    public static KeyMapping key(String name, int key) {
        return new KeyMapping(name, InputConstants.Type./*? if >=26.4 {*//*KEYBOARD*//*?} else {*/KEYSYM/*?}*/, key, KEYS);
    }

    /** Queue a client key mapping for the loader's registration event. */
    public static void queueKeyMapping(KeyMapping mapping) {
        if (KEY_MAPPINGS.stream().anyMatch(existing -> existing.getName().equals(mapping.getName()))) {
            throw new IllegalStateException("Duplicate client key mapping " + mapping.getName());
        }
        KEY_MAPPINGS.add(mapping);
    }

    public static void attach(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            //? if >=26.1 {
            /*event.registerCategory(KEYS);
            *///?}
            KEY_MAPPINGS.forEach(event::register);
        });
        EventBuses.game().addListener((ItemTooltipEvent event) ->
            TOOLTIPS.forEach(change -> change.accept(event.getItemStack(), event.getToolTip())));
        //? if forge {
        EventBuses.game().addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                CLIENT_TICKS.forEach(Runnable::run);
            }
        });
        //?} else {
        /*EventBuses.game().addListener((ClientTickEvent.Post event) ->
            CLIENT_TICKS.forEach(Runnable::run));
        *///?}
        //? if forge {
        modBus.addListener((RegisterGuiOverlaysEvent event) -> {
            for (Overlay overlay : OVERLAYS) {
                event.registerAboveAll(overlay.id(), (gui, graphics, partialTick, width, height) -> overlay.renderer().render(new Canvas(graphics)));
            }
        });
        //?} else if >=26.4 {
        /*EventBuses.game().addListener((RenderHudEvent.Post event) ->
            OVERLAYS.forEach(overlay -> overlay.renderer().render(new Canvas(event.getGuiGraphics()))));
        *///?} else {
        /*modBus.addListener((RegisterGuiLayersEvent event) -> {
            for (Overlay overlay : OVERLAYS) {
                event.registerAboveAll(ACRef.id(overlay.id()), (graphics, deltaTracker) -> overlay.renderer().render(new Canvas(graphics)));
            }
        });
        *///?}
        //? if >=26.1 {
        /*modBus.addListener((AddClientReloadListenersEvent event) ->
            RELOAD_LISTENERS.forEach((id, listener) -> event.addListener(ACRef.id(id), listener)));
        EventBuses.game().addListener((SubmitCustomGeometryEvent event) -> {
            CameraRenderState camera = event.getLevelRenderState().cameraRenderState;
            WorldCanvas canvas = new WorldCanvas(WorldCanvas.FULL_LIGHT);
            drawInWorld(canvas, camera.pos, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
            canvas.submit(event.getPoseStack(), event.getSubmitNodeCollector(), camera);
        });
        *///?} else {
        modBus.addListener((RegisterClientReloadListenersEvent event) -> RELOAD_LISTENERS.values().forEach(event::registerReloadListener));
        EventBuses.game().addListener((RenderLevelStageEvent event) -> {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
            MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
            //? if >=1.21 {
            /*float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
            *///?} else {
            float partialTick = event.getPartialTick();
            //?}
            event.getPoseStack().pushPose();
            drawInWorld(new WorldCanvas(event.getPoseStack(), buffers, WorldCanvas.FULL_LIGHT),
                event.getCamera().getPosition(), partialTick);
            event.getPoseStack().popPose();
            buffers.endBatch(RenderTypeCompat.colors());
        });
        //?}
    }

    private static void drawInWorld(WorldCanvas canvas, Vec3 camera, float partialTick) {
        canvas.pose().translate(-camera.x(), -camera.y(), -camera.z());
        WORLD_DRAWINGS.forEach(drawing -> drawing.render(canvas, partialTick));
    }
}
