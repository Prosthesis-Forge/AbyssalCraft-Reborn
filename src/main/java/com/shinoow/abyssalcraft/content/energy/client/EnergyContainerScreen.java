package com.shinoow.abyssalcraft.content.energy.client;

import com.shinoow.abyssalcraft.content.energy.EnergyContainerMenu;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class EnergyContainerScreen extends MenuScreenCompat<EnergyContainerMenu> {

    private static final ResourceLocation TEXTURE =
        ACRef.id("textures/gui/container/energy_container.png");

    public EnergyContainerScreen(EnergyContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2, 6, 0x404040, false);
        String energy = menu.potentialEnergy() + "/" + menu.maxPotentialEnergy() + " PE";
        graphics.drawString(font, energy, imageWidth / 2 - font.width(energy) / 2, 20, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }
}