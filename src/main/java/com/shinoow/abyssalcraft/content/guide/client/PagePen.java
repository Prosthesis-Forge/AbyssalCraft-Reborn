package com.shinoow.abyssalcraft.content.guide.client;

import com.shinoow.abyssalcraft.platform.client.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;

/**
 * Writes and draws on a page of a Necronomicon, whatever book shows it. All places are measured from the top left
 * corner of the page.
 */
public record PagePen(Canvas canvas, int left, int top, Hover hover, Consumer<List<Component>> tooltip) {

    public static final int WIDTH = 116;
    private static final int INK = 0x333333;

    /** Whether the mouse is over a part of the page. */
    @FunctionalInterface
    public interface Hover {
        boolean isOver(int x, int y, int width, int height);
    }

    /** Draws a line of text from {@code x} on, or around it. It gets smaller where it would be wider than {@code width}. */
    public static void line(Canvas canvas, FormattedCharSequence text, float x, float y, int width, int color, boolean centered) {
        Font font = Minecraft.getInstance().font;
        int length = font.width(text);
        float scale = Math.min(1.0F, width / (float) Math.max(1, length));
        canvas.at(x - (centered ? length * scale / 2.0F : 0.0F), y + (1.0F - scale) * font.lineHeight / 2.0F, scale,
            () -> canvas.text(text, 0, 0, color, false));
    }

    void title(Component text, int y) {
        line(canvas, text.getVisualOrderText(), left + WIDTH / 2.0F, top + y, WIDTH, INK, true);
    }

    /** Writes paragraphs below each other. */
    void text(List<Component> paragraphs, int y) {
        Font font = Minecraft.getInstance().font;
        int next = top + y;
        for (Component paragraph : paragraphs) {
            for (FormattedCharSequence line : font.split(paragraph, WIDTH)) {
                canvas.text(line, left, next, INK, false);
                next += font.lineHeight;
            }
            next += 2;
        }
    }

    /** Draws an item in a square of the given size. */
    void item(ItemStack stack, int x, int y, int size) {
        if (stack.isEmpty()) return;
        canvas.at(left + x, top + y, size / 16.0F, () -> canvas.item(stack, 0, 0));
        if (hover.isOver(x, y, size, size)) tooltip.accept(Screen.getTooltipFromItem(Minecraft.getInstance(), stack));
    }

    /** Marks a square of the given size. */
    void frame(int x, int y, int size, int color) {
        canvas.outline(left + x - 1, top + y - 1, size + 2, size + 2, color);
    }
}
