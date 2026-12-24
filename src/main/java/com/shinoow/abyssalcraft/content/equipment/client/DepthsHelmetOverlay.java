package com.shinoow.abyssalcraft.content.equipment.client;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;

/** The view through the Visage of the Depths. */
public final class DepthsHelmetOverlay {

    private static final ResourceLocation HELMET = ACRef.id("depths_helmet");
    private static final ResourceLocation TEXTURE = ACRef.id("textures/misc/coraliumblur.png");

    private DepthsHelmetOverlay() {}

    public static void register() {
        ClientHooksCompat.queueOverlay("depths_helmet", DepthsHelmetOverlay::render);
    }

    private static void render(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.options.getCameraType().isFirstPerson()) return;
        Item helmet = minecraft.player.getItemBySlot(EquipmentSlot.HEAD).getItem();
        if (!HELMET.equals(BuiltInRegistries.ITEM.getKey(helmet))) return;
        ClientHooksCompat.blitFullscreen(graphics, TEXTURE, width, height, ACConfig.depthsHelmetOverlayOpacity.get().floatValue());
    }
}
