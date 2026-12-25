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
/*import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.FontDescription;
*///?}

/** A screen without a menu. What it draws itself lies over the background and the buttons. */
public abstract class ScreenCompat extends Screen {

    private int mouseX;
    private int mouseY;

    protected ScreenCompat(Component title) {
        super(title);
    }

    protected abstract void drawContents(Canvas canvas);

    /** Where the mouse was when the screen was drawn. */
    protected final int mouseX() {
        return mouseX;
    }

    protected final int mouseY() {
        return mouseY;
    }

    /** Whether the screen itself did something on a click. If not, its buttons get it. */
    protected boolean onClick(boolean isLeft) {
        return false;
    }

    /** Whether the screen itself did something when the wheel was turned. {@code up} is negative for down. */
    protected boolean onScroll(double up) {
        return false;
    }

    /** Draws a widget that would otherwise lie under what the screen draws. It must have been added as unseen. */
    protected final void draw(Canvas canvas, AbstractWidget widget) {
        //? if >=26.4 {
        /*widget.extractRenderState(canvas.graphics());
        *///?} else if >=26.1 {
        /*widget.extractRenderState(canvas.graphics(), mouseX, mouseY, 0.0F);
        *///?} else {
        widget.render(canvas.graphics(), mouseX, mouseY, 0.0F);
        //?}
    }

    private void draw(GuiGraphics graphics, int mouseX, int mouseY) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        drawContents(new Canvas(graphics));
    }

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
        draw(graphics, graphics.mouseX(), graphics.mouseY());
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean isDouble) {
        return onClick(event.isLeftMouse()) || super.mouseClicked(event, isDouble);
    }
    *///?} else if >=26.1 {
    /*@Override
    public final void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        draw(graphics, mouseX, mouseY);
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean isDouble) {
        return onClick(event.button() == 0) || super.mouseClicked(event, isDouble);
    }
    *///?} else {
    @Override
    public final void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        renderBackground(graphics);
        //?}
        super.render(graphics, mouseX, mouseY, partialTick);
        draw(graphics, mouseX, mouseY);
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return onClick(button == 0) || super.mouseClicked(mouseX, mouseY, button);
    }
    //?}

    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, /*? if >=1.21 {*//*double right, *//*?}*/double up) {
        return onScroll(up) || super.mouseScrolled(mouseX, mouseY, /*? if >=1.21 {*//*right, *//*?}*/up);
    }
}
