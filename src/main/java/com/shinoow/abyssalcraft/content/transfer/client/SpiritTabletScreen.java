package com.shinoow.abyssalcraft.content.transfer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import com.shinoow.abyssalcraft.content.transfer.SpiritTabletMenu;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import com.shinoow.abyssalcraft.platform.ACRef;

public final class SpiritTabletScreen extends MenuScreenCompat<SpiritTabletMenu> {

    private static final ResourceLocation TEXTURE = ACRef.id("textures/gui/container/spirit_tablet.png");

    private Button subtypeButton;
    private Button componentsButton;

    public SpiritTabletScreen(SpiritTabletMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        inventoryLabelY = 73;
        subtypeButton = addRenderableWidget(Button.builder(Component.empty(), button -> toggle(0))
            .bounds(leftPos + 122, topPos + 36, 40, 20).build());
        componentsButton = addRenderableWidget(Button.builder(Component.empty(), button -> toggle(1))
            .bounds(leftPos + 122, topPos + 57, 40, 20).build());
        updateLabels();
    }

    private void toggle(int id) {
        if (Minecraft.getInstance().gameMode != null) {
            Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private void updateLabels() {
        if (subtypeButton != null) {
            subtypeButton.setMessage(CommonComponents.optionStatus(menu.ignoreSubtypes()));
        }
        if (componentsButton != null) {
            componentsButton.setMessage(CommonComponents.optionStatus(menu.matchComponents()));
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateLabels();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        graphics.drawString(font, Component.translatable("gui.abyssalcraft.spirit_tablet.subtypes"),
            leftPos + 8, topPos + 42, 0xFF404040, false);
        graphics.drawString(font, Component.translatable("gui.abyssalcraft.spirit_tablet.components"),
            leftPos + 8, topPos + 61, 0xFF404040, false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFF404040, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF404040, false);
    }
}
