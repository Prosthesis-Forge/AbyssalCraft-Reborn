package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import com.shinoow.abyssalcraft.platform.dev.client.ClientDevCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;

/** Optional automated title-screen smoke used by the release runner. */
public final class ClientTitleScreenSmoke {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.rrClientSmoke");
    private static int titleScreenTicks;
    private static boolean completed;

    private ClientTitleScreenSmoke() {}

    public static void register() {
        if (ENABLED) {
            ClientHooksCompat.queueClientTick(ClientTitleScreenSmoke::tick);
        }
    }

    private static void tick() {
        ClientDevCompat.hideWindow();
        if (completed) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (!(ScreenCompat.current() instanceof TitleScreen)) {
            titleScreenTicks = 0;
            return;
        }
        if (++titleScreenTicks < 2) return;
        completed = true;
        System.out.println("RR_CLIENT_TITLE_SMOKE_OK screen=title ticks=" + titleScreenTicks);
        minecraft.stop();
    }
}
