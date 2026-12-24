package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** The icons of all items of the mod with their ids. */
final class ItemGallery extends ScreenCompat {

    private static final int COLUMNS = 16;
    private static final int ROWS = 14;
    private static final int PAGE = COLUMNS * ROWS;
    private static final float ICON = 2.5F;

    private final List<ItemStack> items;

    private ItemGallery(List<ItemStack> items) {
        super(Component.empty());
        this.items = items;
    }

    static List<Gallery.Picture> pictures() {
        List<ItemStack> items = BuiltInRegistries.ITEM.stream()
            .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ModInfo.MOD_ID))
            .map(ItemStack::new).toList();
        List<Gallery.Picture> pictures = new ArrayList<>();
        for (int start = 0; start < items.size(); start += PAGE) {
            List<ItemStack> page = items.subList(start, Math.min(start + PAGE, items.size()));
            pictures.add(new Gallery.Picture("page", 10,
                List.of(() -> Minecraft.getInstance().setScreen(new ItemGallery(page)))));
        }
        return pictures;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void drawContents(Canvas canvas) {
        canvas.fill(0, 0, width, height, 0xFF8090A0);
        int cellWidth = width / COLUMNS;
        int cellHeight = height / ROWS;
        for (int index = 0; index < items.size(); index++) {
            int x = index % COLUMNS * cellWidth;
            int y = index / COLUMNS * cellHeight;
            ItemStack item = items.get(index);
            canvas.at(x + (cellWidth - 16 * ICON) / 2, y + 4, ICON, () -> canvas.item(item, 0, 0));
            String id = BuiltInRegistries.ITEM.getKey(item.getItem()).getPath();
            for (int line = 0; line * 16 < id.length() && line < 2; line++) {
                canvas.shadowed(Component.literal(id.substring(line * 16, Math.min(id.length(), line * 16 + 16))), x + 2, y + 47 + line * 9, 0xFFFFFFFF);
            }
        }
    }
}
