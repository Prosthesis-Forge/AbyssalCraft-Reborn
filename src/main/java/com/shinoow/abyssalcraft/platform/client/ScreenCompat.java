package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A screen without a menu. What it draws itself lies over the background and the buttons. */
public abstract class ScreenCompat extends Screen {

    protected ScreenCompat(Component title) {
        super(title);
    }

    protected abstract void renderContents(GuiGraphics graphics, int mouseX, int mouseY);

    @Override
    public final void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        renderBackground(graphics);
        //?}
        super.render(graphics, mouseX, mouseY, partialTick);
        renderContents(graphics, mouseX, mouseY);
    }
}
