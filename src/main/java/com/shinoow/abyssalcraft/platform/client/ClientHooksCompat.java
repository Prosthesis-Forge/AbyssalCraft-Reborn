package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

//? if forge {
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
*///?}

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.item.ItemStack;

/**
 * Registers HUD overlays, resource reload listeners, key mappings and client ticks. Forge and NeoForge differ in
 * how an overlay is registered and drawn; {@link HudRenderer} hides that.
 */
public final class ClientHooksCompat {

    /** A version-neutral HUD overlay: draw onto the in-game gui at the given screen size. */
    @FunctionalInterface
    public interface HudRenderer {
        void render(GuiGraphics graphics, int width, int height);
    }

    private record Overlay(String id, HudRenderer renderer) {}

    private static final List<Overlay> OVERLAYS = new ArrayList<>();
    private static final List<PreparableReloadListener> RELOAD_LISTENERS = new ArrayList<>();
    private static final List<Runnable> CLIENT_TICKS = new ArrayList<>();
    private static final List<BiConsumer<ItemStack, List<Component>>> TOOLTIPS = new ArrayList<>();
    private static final List<KeyMapping> KEY_MAPPINGS = new ArrayList<>();

    private ClientHooksCompat() {}

    /** Queue a HUD overlay (client-side, before {@link #attach}). */
    public static void queueOverlay(String id, HudRenderer renderer) {
        OVERLAYS.add(new Overlay(id, renderer));
    }

    /** Queue a client resource-reload listener (client-side, before {@link #attach}). */
    public static void queueReloadListener(PreparableReloadListener listener) {
        RELOAD_LISTENERS.add(listener);
    }

    /** Queue work that runs once after each client game tick. */
    public static void queueClientTick(Runnable tick) {
        CLIENT_TICKS.add(tick);
    }

    /** Queue a change to the finished tooltip of every item. */
    public static void queueTooltip(BiConsumer<ItemStack, List<Component>> change) {
        TOOLTIPS.add(change);
    }

    /** Queue a client key mapping for the loader's registration event. */
    public static void queueKeyMapping(KeyMapping mapping) {
        if (KEY_MAPPINGS.stream().anyMatch(existing -> existing.getName().equals(mapping.getName()))) {
            throw new IllegalStateException("Duplicate client key mapping " + mapping.getName());
        }
        KEY_MAPPINGS.add(mapping);
    }

    /** Draw a full-screen textured HUD layer with a clamped alpha. */
    public static void blitFullscreen(GuiGraphics graphics, ResourceLocation texture,
                                      int width, int height, float alpha) {
        float resolvedAlpha = Math.max(0.0F, Math.min(1.0F, alpha));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1.0F, 1.0F, 1.0F, resolvedAlpha);
        graphics.blit(texture, 0, 0, 0.0F, 0.0F, width, height, width, height);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    public static void attach(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent event) ->
            KEY_MAPPINGS.forEach(event::register));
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
                event.registerAboveAll(overlay.id(), (gui, graphics, partialTick, width, height) -> overlay.renderer().render(graphics, width, height));
            }
        });
        //?} else {
        /*modBus.addListener((RegisterGuiLayersEvent event) -> {
            for (Overlay overlay : OVERLAYS) {
                event.registerAboveAll(ACRef.id(overlay.id()), (graphics, deltaTracker) -> overlay.renderer().render(graphics, graphics.guiWidth(), graphics.guiHeight()));
            }
        });
        *///?}
        modBus.addListener((RegisterClientReloadListenersEvent event) -> {
            for (PreparableReloadListener listener : RELOAD_LISTENERS) {
                event.registerReloadListener(listener);
            }
        });
    }
}
