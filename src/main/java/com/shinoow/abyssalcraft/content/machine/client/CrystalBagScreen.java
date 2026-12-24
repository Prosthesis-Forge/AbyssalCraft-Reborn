package com.shinoow.abyssalcraft.content.machine.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagMenu;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import com.shinoow.abyssalcraft.platform.ACRef;

public final class CrystalBagScreen extends MenuScreenCompat<CrystalBagMenu> {

    private static final ResourceLocation TEXTURE = ACRef.id("textures/gui/container/crystalbag.png");

    public CrystalBagScreen(CrystalBagMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 118 + menu.rows() * 18;
        inventoryLabelY = imageHeight - 98;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int rowsHeight = menu.rows() * 18;
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, rowsHeight + 17);
        graphics.blit(TEXTURE, leftPos, topPos + rowsHeight + 17, 0, 160, imageWidth, 96);
    }
}