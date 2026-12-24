package com.shinoow.abyssalcraft.dev.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.core.ModInfo;

/** The icons of all items of the mod with their ids. */
final class ItemGallery extends Screen {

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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xFF8090A0);
        int cellWidth = width / COLUMNS;
        int cellHeight = height / ROWS;
        PoseStack pose = graphics.pose();
        for (int index = 0; index < items.size(); index++) {
            int x = index % COLUMNS * cellWidth;
            int y = index / COLUMNS * cellHeight;
            pose.pushPose();
            pose.translate(x + (cellWidth - 16 * ICON) / 2, y + 4, 0.0F);
            pose.scale(ICON, ICON, 1.0F);
            graphics.renderItem(items.get(index), 0, 0);
            pose.popPose();
            String id = BuiltInRegistries.ITEM.getKey(items.get(index).getItem()).getPath();
            for (int line = 0; line * 16 < id.length() && line < 2; line++) {
                graphics.drawString(font, id.substring(line * 16, Math.min(id.length(), line * 16 + 16)),
                    x + 2, y + 47 + line * 9, 0xFFFFFFFF);
            }
        }
    }
}
