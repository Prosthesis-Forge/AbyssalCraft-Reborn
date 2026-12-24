package com.shinoow.abyssalcraft.content.guide.client;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * Writes and draws on a page of a Necronomicon, whatever book shows it. All places are measured from the top left
 * corner of the page.
 */
public record PagePen(GuiGraphics graphics, int left, int top, Hover hover, Consumer<List<Component>> tooltip) {

    public static final int WIDTH = 116;
    private static final int INK = 0x333333;

    /** Whether the mouse is over a part of the page. */
    @FunctionalInterface
    public interface Hover {
        boolean isOver(int x, int y, int width, int height);
    }

    /** Draws a line of text from {@code x} on, or around it. It gets smaller where it would be wider than {@code width}. */
    public static void line(GuiGraphics graphics, FormattedCharSequence text, float x, float y, int width, int color, boolean centered) {
        Font font = Minecraft.getInstance().font;
        int length = font.width(text);
        float scale = Math.min(1.0F, width / (float) Math.max(1, length));
        graphics.pose().pushPose();
        graphics.pose().translate(x - (centered ? length * scale / 2.0F : 0.0F), y + (1.0F - scale) * font.lineHeight / 2.0F, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    void title(Component text, int y) {
        line(graphics, text.getVisualOrderText(), left + WIDTH / 2.0F, top + y, WIDTH, INK, true);
    }

    /** Writes paragraphs below each other. */
    void text(List<Component> paragraphs, int y) {
        Font font = Minecraft.getInstance().font;
        int next = top + y;
        for (Component paragraph : paragraphs) {
            for (FormattedCharSequence line : font.split(paragraph, WIDTH)) {
                graphics.drawString(font, line, left, next, INK, false);
                next += font.lineHeight;
            }
            next += 2;
        }
    }

    /** Draws an item in a square of the given size. */
    void item(ItemStack stack, int x, int y, int size) {
        if (stack.isEmpty()) return;
        graphics.pose().pushPose();
        graphics.pose().translate(left + x, top + y, 0.0F);
        graphics.pose().scale(size / 16.0F, size / 16.0F, 1.0F);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
        if (hover.isOver(x, y, size, size)) tooltip.accept(Screen.getTooltipFromItem(Minecraft.getInstance(), stack));
    }

    /** Marks a square of the given size. */
    void frame(int x, int y, int size, int color) {
        graphics.renderOutline(left + x - 1, top + y - 1, size + 2, size + 2, color);
    }
}
