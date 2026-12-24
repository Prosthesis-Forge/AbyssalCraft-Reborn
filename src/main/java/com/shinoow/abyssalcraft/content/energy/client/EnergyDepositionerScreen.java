package com.shinoow.abyssalcraft.content.energy.client;

import java.util.Locale;

import com.shinoow.abyssalcraft.content.energy.EnergyDepositionerMenu;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class EnergyDepositionerScreen extends MenuScreenCompat<EnergyDepositionerMenu> {

    private static final ResourceLocation TEXTURE =
        ACRef.id("textures/gui/container/energy_depositioner.png");

    public EnergyDepositionerScreen(EnergyDepositionerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int progressWidth = Math.round(menu.progress() * 24.0F);
        if (progressWidth > 0) {
            graphics.blit(TEXTURE, leftPos + 76, topPos + 38, 176, 14, progressWidth + 1, 16);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2, 6, 0x404040, false);
        String energy = menu.potentialEnergy() + "/" + menu.maxPotentialEnergy() + " PE";
        graphics.drawString(font, energy, imageWidth / 2 - font.width(energy) / 2, 20, 0x404040, false);
        String state = Component.translatable("gui.abyssalcraft.energy_depositioner.state",
            menu.tolerance(), menu.collectorCount(), menu.activeAmplifier() == null
                ? Component.translatable("gui.abyssalcraft.none")
                : Component.translatable("gui.abyssalcraft.necronomicon.patchouli.amplifier."
                    + menu.activeAmplifier().name().toLowerCase(Locale.ROOT))).getString();
        graphics.drawString(font, state, imageWidth / 2 - font.width(state) / 2, 60, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }
}