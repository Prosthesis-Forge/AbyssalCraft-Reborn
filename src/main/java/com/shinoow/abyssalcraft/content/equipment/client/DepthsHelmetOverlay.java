package com.shinoow.abyssalcraft.content.equipment.client;

import com.shinoow.abyssalcraft.core.client.ClientFxConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/** The view through the Visage of the Depths. */
public final class DepthsHelmetOverlay {

    private DepthsHelmetOverlay() {}

    public static void register() {
        ClientHooksCompat.queueOverlay("depths_helmet", DepthsHelmetOverlay::render);
    }

    private static void render(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !minecraft.options.getCameraType().isFirstPerson()
                || !ACRef.id("depths_helmet").equals(
                    BuiltInRegistries.ITEM.getKey(
                        player.getItemBySlot(EquipmentSlot.HEAD).getItem()))) return;
        ClientHooksCompat.blitFullscreen(graphics, ACRef.id("textures/misc/coraliumblur.png"),
            width, height, ClientFxConfig.depthsHelmetOverlayOpacity());
    }
}
