package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

//? if >=26.1 {
/*import net.minecraft.network.chat.FontDescription;
*///?}

/** A screen without a menu. What it draws itself lies over the background and the buttons. */
public abstract class ScreenCompat extends Screen {

    protected ScreenCompat(Component title) {
        super(title);
    }

    protected abstract void drawContents(Canvas canvas);

    /** The open screen, or {@code null} in the world. */
    @Nullable
    public static Screen current() {
        return Minecraft.getInstance()./*? if >=26.4 {*//*gui.screen()*//*?} else {*/screen/*?}*/;
    }

    /** Opens a screen, or closes the open one with {@code null}. */
    public static void open(@Nullable Screen screen) {
        Minecraft.getInstance()./*? if >=26.4 {*//*gui.*//*?}*/setScreen(screen);
    }

    public static void show(AbstractWidget widget, boolean visible) {
        //? if >=26.4 {
        /*widget.setVisible(visible);
        *///?} else {
        widget.visible = visible;
        //?}
    }

    public static Style withFont(Style style, ResourceLocation font) {
        return style.withFont(/*? if >=26.1 {*//*new FontDescription.Resource(font)*//*?} else {*/font/*?}*/);
    }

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
