package com.shinoow.abyssalcraft.content.machine.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import com.shinoow.abyssalcraft.core.menu.MachineMenu;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;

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

    private final ResourceLocation texture;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.texture = ACRef.id("textures/gui/container/" + menu.machine().id() + ".png");
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int arrow = Math.round(menu.progress() * ARROW_WIDTH);
        if (arrow > 0) graphics.blit(texture, leftPos + ARROW_X, topPos + ARROW_Y, 176, 14, arrow, ARROW_HEIGHT);
        int flame = Math.round(menu.burn() * FLAME_HEIGHT);
        if (flame > 0) {
            int burnt = FLAME_HEIGHT - flame;
            graphics.blit(texture, leftPos + FLAME_X, topPos + FLAME_Y + burnt, 176, burnt, FLAME_WIDTH, flame);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }
}
