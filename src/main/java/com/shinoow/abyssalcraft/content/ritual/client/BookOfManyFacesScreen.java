package com.shinoow.abyssalcraft.content.ritual.client;

import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.content.ritual.item.BookOfManyFacesMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class BookOfManyFacesScreen extends MenuScreenCompat<BookOfManyFacesMenu> {

    private static final int INK = 0;

    private int page;
    private Button previous;
    private Button next;

    public BookOfManyFacesScreen(BookOfManyFacesMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "face_book", 160);
    }

    @Override
    protected void init() {
        super.init();
        previous = addRenderableWidget(Button.builder(Component.literal("<"), button -> turn(-1))
            .bounds(leftPos + 20, topPos + 134, 20, 18).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"), button -> turn(1))
            .bounds(leftPos + 132, topPos + 134, 20, 18).build());
        updateButtons();
    }

    private void turn(int direction) {
        page = Math.max(0, Math.min(menu.pageCount() - 1, page + direction));
        updateButtons();
    }

    private void updateButtons() {
        if (previous != null) ScreenCompat.show(previous, page > 0);
        if (next != null) ScreenCompat.show(next, page + 1 < menu.pageCount());
    }

    @Override
    protected void drawLabels(Canvas canvas) {
        canvas.text(Component.translatable("gui.abyssalcraft.facebook.name"), 20, 16, INK);
        Component size = Component.translatable("gui.abyssalcraft.facebook.crystal_size");
        canvas.text(size, imageWidth - 22 - font.width(size), 16, INK);
        List<BookOfManyFacesMenu.FaceEntry> entries = menu.page(page);
        for (int index = 0; index < entries.size(); index++) {
            BookOfManyFacesMenu.FaceEntry entry = entries.get(index);
            int y = 28 + index * 20;
            List<FormattedCharSequence> lines = font.split(Component.literal(entry.name()), 90);
            for (int line = 0; line < Math.min(2, lines.size()); line++) {
                canvas.text(lines.get(line), 20, y + line * 9, INK, false);
            }
            canvas.item(crystalForSize(entry.crystalSize()), 115, y - 2);
        }
    }

    private static ItemStack crystalForSize(int size) {
        Crystals.Element iron = Crystals.element("iron");
        return switch (size) {
            case 1 -> new ItemStack(iron.crystal().get());
            case 2 -> new ItemStack(iron.cluster().get());
            default -> new ItemStack(iron.shard().get());
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
