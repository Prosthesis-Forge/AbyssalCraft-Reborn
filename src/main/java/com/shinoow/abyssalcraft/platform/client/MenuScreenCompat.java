package com.shinoow.abyssalcraft.platform.client;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The screen of a menu: a picture with two titles, and the tooltip of the item under the mouse. */
public abstract class MenuScreenCompat<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    protected static final int TEXT = 0x404040;
    private static final int WIDTH = 176;
    private static final int HEIGHT = 166;

    private final ResourceLocation texture;

    protected MenuScreenCompat(M menu, Inventory inventory, Component title, String texture) {
        this(menu, inventory, title, texture, HEIGHT);
    }

    protected MenuScreenCompat(M menu, Inventory inventory, Component title, String texture, int height) {
        //? if >=26.1 {
        /*super(menu, inventory, title, WIDTH, height);
        *///?} else {
        super(menu, inventory, title);
        imageWidth = WIDTH;
        imageHeight = height;
        inventoryLabelY = height - 94;
        //?}
        this.texture = ACRef.id("textures/gui/" + texture + ".png");
    }

    /** Draws what lies below the items, measured from the corner of the screen. */
    protected void drawBackground(Canvas canvas) {
        picture(canvas, 0, 0, 0, 0, imageWidth, imageHeight);
    }

    /** Writes on the picture, measured from its corner. */
    protected void drawLabels(Canvas canvas) {
        drawLabels(canvas, TEXT);
    }

    protected final void drawLabels(Canvas canvas, int color) {
        canvas.text(title, titleLabelX, titleLabelY, color);
        canvas.text(playerInventoryTitle, inventoryLabelX, inventoryLabelY, color);
    }

    /** Writes a line in the middle between the left and the right edge. */
    protected final void middle(Canvas canvas, Component text, int y) {
        canvas.text(text, (imageWidth - font.width(text)) / 2, y, TEXT);
    }

    /** Draws a part of the picture at a place measured from the corner of the window. */
    protected final void picture(Canvas canvas, int x, int y, int u, int v, int width, int height) {
        if (width > 0 && height > 0) canvas.picture(texture, leftPos + x, topPos + y, u, v, width, height);
    }

    /** Whether the title stands in the middle instead of on the left. */
    protected boolean isTitleCentered() {
        return false;
    }

    @Override
    protected void init() {
        super.init();
        if (isTitleCentered()) titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    /** Tells the server which button of the menu was pressed. */
    protected final void press(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphics graphics) {
        super.extractBackground(graphics);
        drawBackground(new Canvas(graphics));
    }

    @Override
    protected void extractLabels(GuiGraphics graphics) {
        drawLabels(new Canvas(graphics));
    }
    *///?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawBackground(new Canvas(graphics));
    }

    @Override
    protected void extractLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        drawLabels(new Canvas(graphics));
    }
    *///?} else {
    @Override
    protected final void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawBackground(new Canvas(graphics));
    }

    @Override
    protected final void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        drawLabels(new Canvas(graphics));
    }

    @Override
    public final void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        renderBackground(graphics);
        //?}
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
    //?}
}
