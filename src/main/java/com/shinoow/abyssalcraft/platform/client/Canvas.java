package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

//? if <26.1 {
import com.mojang.blaze3d.systems.RenderSystem;
//?}

//? if >=26.1 && <26.4 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}

//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?}

/** Draws on the screen. Colors are written as alpha, red, green and blue; a text without alpha is opaque. */
public record Canvas(GuiGraphics graphics) {

    /** The width and height of the pictures of the mod for screens. */
    private static final int PICTURE = 256;
    private static final int OPAQUE = 0xFF000000;

    public int width() {
        return graphics.guiWidth();
    }

    public int height() {
        return graphics.guiHeight();
    }

    public void fill(int left, int top, int right, int bottom, int color) {
        graphics.fill(left, top, right, bottom, color);
    }

    /** Draws the edge of a rectangle, one pixel wide. */
    public void outline(int x, int y, int width, int height, int color) {
        fill(x, y, x + width, y + 1, color);
        fill(x, y + height - 1, x + width, y + height, color);
        fill(x, y + 1, x + 1, y + height - 1, color);
        fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    /** Draws a part of a picture for screens. */
    public void picture(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        picture(texture, x, y, u, v, width, height, PICTURE, PICTURE);
    }

    /** Draws a part of a picture that is {@code pictureWidth} wide and {@code pictureHeight} high. */
    public void picture(ResourceLocation texture, int x, int y, int u, int v, int width, int height, int pictureWidth, int pictureHeight) {
        //? if >=26.4 {
        /*graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, pictureWidth, pictureHeight);
        *///?} else if >=26.1 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, pictureWidth, pictureHeight);
        *///?} else {
        graphics.blit(texture, x, y, u, v, width, height, pictureWidth, pictureHeight);
        //?}
    }

    /** Covers the whole screen with a picture. */
    public void cover(ResourceLocation texture, float alpha) {
        int width = width();
        int height = height();
        //? if >=26.1 {
        /*int color = Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F) << 24 | 0xFFFFFF;
        *///?}
        //? if >=26.4 {
        /*graphics.blit(GuiPipeline.TEXTURED, texture, 0, 0, 0.0F, 0.0F, width, height, width, height, color);
        *///?} else if >=26.1 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, width, height, width, height, color);
        *///?} else {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1.0F, 1.0F, 1.0F, Math.max(0.0F, Math.min(1.0F, alpha)));
        graphics.blit(texture, 0, 0, 0.0F, 0.0F, width, height, width, height);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        //?}
    }

    public void text(FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        int visible = (color & OPAQUE) == 0 ? color | OPAQUE : color;
        Font font = Minecraft.getInstance().font;
        //? if >=26.1 {
        /*graphics.text(font, text, x, y, visible, shadow);
        *///?} else {
        graphics.drawString(font, text, x, y, visible, shadow);
        //?}
    }

    public void text(Component text, int x, int y, int color) {
        text(text.getVisualOrderText(), x, y, color, false);
    }

    public void text(String text, int x, int y, int color) {
        text(Component.literal(text), x, y, color);
    }

    public void shadowed(Component text, int x, int y, int color) {
        text(text.getVisualOrderText(), x, y, color, true);
    }

    /** Writes a text with a shadow around {@code x}. */
    public void centered(Component text, int x, int y, int color) {
        shadowed(text, x - Minecraft.getInstance().font.width(text) / 2, y, color);
    }

    public void item(ItemStack stack, int x, int y) {
        //? if >=26.1 {
        /*graphics.item(stack, x, y);
        *///?} else {
        graphics.renderItem(stack, x, y);
        //?}
    }

    public void tooltip(List<Component> lines, int x, int y) {
        Font font = Minecraft.getInstance().font;
        //? if >=26.1 {
        /*graphics.setComponentTooltipForNextFrame(font, lines, x, y);
        *///?} else {
        graphics.renderComponentTooltip(font, lines, x, y);
        //?}
    }

    /** Draws with the given place as origin and in another size. */
    public void at(float x, float y, float scale, Runnable drawing) {
        //? if >=26.1 {
        /*graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        drawing.run();
        graphics.pose().popMatrix();
        *///?} else {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        drawing.run();
        graphics.pose().popPose();
        //?}
    }

    /** Draws nothing outside a rectangle. */
    public void within(int left, int top, int right, int bottom, Runnable drawing) {
        graphics.enableScissor(left, top, right, bottom);
        drawing.run();
        graphics.disableScissor();
    }
}
