package com.shinoow.abyssalcraft.content.transfer.client;

import com.shinoow.abyssalcraft.content.transfer.SpiritTabletItem;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletStorage;
import com.shinoow.abyssalcraft.content.transfer.TransferRoute;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shows the mode, filter and route of the held spirit tablet, and the route also in the world. */
public final class SpiritTabletOverlay {

    private static final String TEXT = "gui.abyssalcraft.spirit_tablet.";
    private static final int ROUTE_INTERVAL = 10;
    private static final int GOOD = 0xFF59C6B4;
    private static final int BAD = 0xFFFF7777;
    private static final int PLAIN = 0xFFD7D8D9;

    private SpiritTabletOverlay() {}

    public static void register() {
        ClientHooksCompat.queueOverlay("spirit_tablet", SpiritTabletOverlay::render);
        ClientHooksCompat.queueClientTick(SpiritTabletOverlay::showRoute);
    }

    private static void showRoute() {
        Player player = Minecraft.getInstance().player;
        if (player == null || Minecraft.getInstance().isPaused() || player.tickCount % ROUTE_INTERVAL != 0) return;
        ItemStack tablet = heldTablet(player);
        if (tablet != null && SpiritTabletStorage.isRouteDimension(tablet, player.level().dimension().location())) {
            TransferRouteParticles.show(SpiritTabletStorage.route(tablet));
        }
    }

    private static void render(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) return;
        ItemStack tablet = heldTablet(player);
        if (tablet == null) return;

        int routeSize = SpiritTabletStorage.route(tablet).size();
        boolean usable = SpiritTabletStorage.isRouteDimension(tablet, player.level().dimension().location());
        Component route = routeSize == 0 ? Component.translatable(TEXT + "no_route")
            : Component.translatable(TEXT + "route", routeSize, Component.translatable(
                ACRef.parse(SpiritTabletStorage.routeDimension(tablet)).toLanguageKey("dimension")));
        MutableComponent filter = Component.translatable(TEXT + "filter",
            SpiritTabletStorage.filterCount(tablet), TransferRoute.Filter.SIZE);
        if (SpiritTabletStorage.ignoreSubtypes(tablet)) filter.append("  ").append(Component.translatable(TEXT + "subtypes"));
        if (SpiritTabletStorage.matchComponents(tablet)) filter.append("  ").append(Component.translatable(TEXT + "components"));

        int y = height - 34; // below the chat
        graphics.drawString(minecraft.font, Component.translatable("tooltip.abyssalcraft.spirit_tablet.mode",
            SpiritTabletStorage.modeName(tablet)), 6, y, GOOD);
        graphics.drawString(minecraft.font, filter, 6, y + 10, PLAIN);
        graphics.drawString(minecraft.font, route, 6, y + 20, usable || routeSize == 0 ? GOOD : BAD);
    }

    private static ItemStack heldTablet(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof SpiritTabletItem) return main;
        ItemStack off = player.getOffhandItem();
        return off.getItem() instanceof SpiritTabletItem ? off : null;
    }
}
