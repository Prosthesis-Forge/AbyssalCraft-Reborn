package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A screen without a menu. What it draws itself lies over the background and the buttons. */
public abstract class ScreenCompat extends Screen {

    protected ScreenCompat(Component title) {
        super(title);
    }

    protected abstract void drawContents(Canvas canvas);

    //? if >=26.4 {
    /*@Override
    public final void extractRenderState(GuiGraphics graphics) {
        super.extractRenderState(graphics);
        drawContents(new Canvas(graphics));
    }
    *///?} else if >=26.1 {
    /*@Override
    public final void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawContents(new Canvas(graphics));
    }
    *///?} else {
    @Override
    public final void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        renderBackground(graphics);
        //?}
        super.render(graphics, mouseX, mouseY, partialTick);
        drawContents(new Canvas(graphics));
    }
    //?}
}
