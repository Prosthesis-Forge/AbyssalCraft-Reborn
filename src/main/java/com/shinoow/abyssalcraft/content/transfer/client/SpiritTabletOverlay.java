package com.shinoow.abyssalcraft.content.transfer.client;

import com.shinoow.abyssalcraft.content.transfer.SpiritTabletItem;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletStorage;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shows the mode, filter and route of the held spirit tablet as the server last sent them. */
public final class SpiritTabletOverlay {

    private SpiritTabletOverlay() {}

    public static void register() {
        ClientHooksCompat.queueOverlay("spirit_tablet", SpiritTabletOverlay::render);
    }

    private static void render(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) return;
        ItemStack tablet = heldTablet(player);
        if (tablet == null) return;

        int x = 6;
        int y = height - 44;
        int routeSize = SpiritTabletStorage.route(tablet).size();
        String dimension = SpiritTabletStorage.routeDimension(tablet);
        String route = routeSize == 0 ? "-" : routeSize + " @ " + dimension;
        graphics.drawString(minecraft.font, "Spirit Tablet  " + modeName(SpiritTabletStorage.mode(tablet)),
            x, y, 0xFF59C6B4);
        graphics.drawString(minecraft.font,
            "Filter " + SpiritTabletStorage.filterCount(tablet) + "/" + SpiritTabletStorage.FILTER_SIZE
                + "  subtype=" + onOff(SpiritTabletStorage.ignoreSubtypes(tablet))
                + "  data=" + onOff(SpiritTabletStorage.matchComponents(tablet)),
            x, y + 10, 0xFFD7D8D9);
        graphics.drawString(minecraft.font, "Path " + route, x, y + 20,
            SpiritTabletStorage.isRouteDimension(tablet, player.level().dimension().location())
                ? 0xFF59C6B4 : 0xFFFF7777);
    }

    private static ItemStack heldTablet(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof SpiritTabletItem) return main;
        ItemStack off = player.getOffhandItem();
        return off.getItem() instanceof SpiritTabletItem ? off : null;
    }

    private static String modeName(int mode) {
        return switch (mode) {
            case 0 -> "path";
            case 1 -> "configure";
            default -> "clear";
        };
    }

    private static String onOff(boolean value) {
        return value ? "on" : "off";
    }
}
