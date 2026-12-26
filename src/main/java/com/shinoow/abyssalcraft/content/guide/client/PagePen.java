package com.shinoow.abyssalcraft.content.guide.client;

import com.shinoow.abyssalcraft.platform.client.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Writes and draws on a page of a Necronomicon. All places are measured from the top left corner of the page.
 */
record PagePen(Canvas canvas, int left, int top, Book book) {

    /** The book around the page. Its places are those of the canvas. */
    interface Book {

        boolean isMouseOver(int x, int y, int width, int height);

        /** Tells what an item under the mouse is. */
        void showItem(ItemStack stack);

        BookColors colors();

        /** Draws the ornament below a title. */
        void underline(Canvas canvas, int x, int y);
    }

    static final int WIDTH = 116;
    static final int HEIGHT = 156;
    /** Where the text below a title begins. */
    static final int BODY = 18;
    private static final int INK = 0x333333;
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_HEIGHT = 18;
    private static final int PARAGRAPH = 2;
    private static final float SMALLEST = 0.4F;
    /** The notes in the margin begin here, and are smaller than the text of the book. */
    private static final int NOTES = 34;
    private static final float SMALL = 0.85F;
    private static final Component GAP = Component.literal(" ");

    /** Draws a line of text from {@code x} on, or around it. It gets smaller where it would be wider than {@code width}. */
    private static void line(Canvas canvas, FormattedCharSequence text, float x, float y, int width, int color, boolean centered) {
        Font font = Minecraft.getInstance().font;
        int length = font.width(text);
        float scale = Math.min(1.0F, width / (float) Math.max(1, length));
        canvas.at(x - (centered ? length * scale / 2.0F : 0.0F), y + (1.0F - scale) * font.lineHeight / 2.0F, scale,
            () -> canvas.text(text, 0, 0, color, false));
    }

    void title(Component text, int y) {
        line(canvas, text.getVisualOrderText(), left + WIDTH / 2.0F, top + y, WIDTH, INK, true);
        book.underline(canvas, left, top + y + 9);
    }

    /** Writes one line, smaller if it would leave the page. */
    void line(Component text, int x, int y) {
        line(canvas, text.getVisualOrderText(), left + x, top + y, WIDTH - x, INK, false);
    }

    /** Writes paragraphs below each other, smaller if they would leave the page. */
    void text(List<Component> paragraphs, int y) {
        text(paragraphs, y, 1.0F);
    }

    /** Writes what others have noted in the margin, one below the other. */
    void notes(List<Component> notes) {
        List<Component> paragraphs = new ArrayList<>();
        for (Component note : notes) {
            if (!paragraphs.isEmpty()) paragraphs.add(GAP);
            paragraphs.add(note);
        }
        text(paragraphs, NOTES, SMALL);
    }

    private void text(List<Component> paragraphs, int y, float largest) {
        Font font = Minecraft.getInstance().font;
        float scale = largest;
        List<List<FormattedCharSequence>> written = split(font, paragraphs, scale);
        while (scale > SMALLEST && height(font, written) * scale > HEIGHT - y) {
            scale -= 0.05F;
            written = split(font, paragraphs, scale);
        }
        List<List<FormattedCharSequence>> lines = written;
        canvas.at(left, top + y, scale, () -> {
            int next = 0;
            for (List<FormattedCharSequence> paragraph : lines) {
                for (FormattedCharSequence line : paragraph) {
                    canvas.text(line, 0, next, INK, false);
                    next += font.lineHeight;
                }
                next += PARAGRAPH;
            }
        });
    }

    private static List<List<FormattedCharSequence>> split(Font font, List<Component> paragraphs, float scale) {
        List<List<FormattedCharSequence>> lines = new ArrayList<>();
        for (Component paragraph : paragraphs) lines.add(font.split(paragraph, (int) (WIDTH / scale)));
        return lines;
    }

    private static int height(Font font, List<List<FormattedCharSequence>> paragraphs) {
        return paragraphs.stream().mapToInt(lines -> lines.size() * font.lineHeight + PARAGRAPH).sum() - PARAGRAPH;
    }

    /** Draws an item in a square of the given size. It tells what it is under the mouse. */
    void item(ItemStack stack, int x, int y, int size) {
        if (stack.isEmpty()) return;
        icon(stack, x, y, size);
        if (isMouseOver(x, y, size, size)) book.showItem(stack);
    }

    void icon(ItemStack stack, int x, int y, int size) {
        canvas.at(left + x, top + y, size / 16.0F, () -> canvas.item(stack, 0, 0));
    }

    /** Draws the illustration in a file, 200 pixels wide and high, at half its size. */
    void illustration(ResourceLocation file, int x, int y) {
        canvas.at(left + x, top + y, 0.5F, () -> canvas.picture(file, 0, 0, 0, 0, 200, 200));
    }

    /** Draws an arrow to the right, 14 pixels long. */
    void arrow(int x, int y) {
        int color = book.colors().arrow();
        canvas.fill(left + x, top + y + 3, left + x + 10, top + y + 5, color);
        for (int column = 0; column < 4; column++) {
            canvas.fill(left + x + 10 + column, top + y + column, left + x + 11 + column, top + y + 8 - column, color);
        }
    }

    /** Draws the frame of a cell in a crafting grid. */
    void cell(int x, int y, int size) {
        frame(x, y, size, book.colors().grid());
    }

    /** Draws a frame around a square of the given size. */
    void frame(int x, int y, int size, int color) {
        canvas.outline(left + x - 1, top + y - 1, size + 2, size + 2, color);
    }

    boolean isMouseOver(int x, int y, int width, int height) {
        return book.isMouseOver(left + x, top + y, width, height);
    }

    /** Marks a line of a list if the mouse is over it, and tells whether it is. */
    boolean mark(int y, int height) {
        boolean over = isMouseOver(0, y, WIDTH, height);
        if (over) canvas.fill(left, top + y, left + WIDTH, top + y + height, book.colors().mark());
        return over;
    }

    /** Draws a button, and tells whether the mouse is over it. */
    boolean button(Component text, int x, int y) {
        boolean over = isMouseOver(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        BookColors colors = book.colors();
        canvas.fill(left + x, top + y, left + x + BUTTON_WIDTH, top + y + BUTTON_HEIGHT,
            over ? colors.buttonUnderMouse() : colors.button());
        canvas.centered(text, left + x + BUTTON_WIDTH / 2, top + y + 5, colors.buttonText());
        return over;
    }
}
