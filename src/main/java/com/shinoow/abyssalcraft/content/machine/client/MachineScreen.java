package com.shinoow.abyssalcraft.content.machine.client;

import com.shinoow.abyssalcraft.core.menu.MachineMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The screen of the crystallizer, the transmutator and the engraver. Their pictures have the same layout. */
public final class MachineScreen extends MenuScreenCompat<MachineMenu> {

    public static final int ARROW_X = 79;
    public static final int ARROW_Y = 34;
    public static final int ARROW_WIDTH = 24;
    public static final int ARROW_HEIGHT = 16;
    private static final int FLAME_X = 56;
    private static final int FLAME_Y = 36;
    private static final int FLAME_WIDTH = 14;
    private static final int FLAME_HEIGHT = 13;
    private static final int LABEL_COLOR = 0xFFFFFF;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/" + menu.machine().id());
    }

    @Override
    protected void drawBackground(Canvas canvas) {
        super.drawBackground(canvas);
        picture(canvas, ARROW_X, ARROW_Y, 176, 14, Math.round(menu.progress() * ARROW_WIDTH), ARROW_HEIGHT);
        int flame = Math.round(menu.burn() * FLAME_HEIGHT);
        int burnt = FLAME_HEIGHT - flame;
        picture(canvas, FLAME_X, FLAME_Y + burnt, 176, burnt, FLAME_WIDTH, flame);
    }

    @Override
    protected void drawLabels(Canvas canvas) {
        drawLabels(canvas, LABEL_COLOR);
    }
}
