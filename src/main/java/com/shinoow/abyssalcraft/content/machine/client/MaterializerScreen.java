package com.shinoow.abyssalcraft.content.machine.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import com.shinoow.abyssalcraft.content.machine.materializer.MaterializerMenu;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import com.shinoow.abyssalcraft.platform.ACRef;

/** Screen of the materializer. */
public class MaterializerScreen extends MenuScreenCompat<MaterializerMenu> {

    private static final ResourceLocation TEXTURE = ACRef.id("textures/gui/container/materializer.png");

    private Button previous;
    private Button next;

    public MaterializerScreen(MaterializerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        previous = addRenderableWidget(pageButton("<", 0, 104));
        next = addRenderableWidget(pageButton(">", 1, 158));
        updateButtons();
    }

    private Button pageButton(String label, int direction, int x) {
        return Button.builder(Component.literal(label), button ->
                Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, direction))
            .bounds(leftPos + x, topPos + 4, 10, 11).build();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtons();
    }

    private void updateButtons() {
        previous.visible = next.visible = menu.maxPage() > 0;
        previous.active = menu.page() > 0;
        next.active = menu.page() < menu.maxPage();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        if (menu.maxPage() == 0) return;
        String page = (menu.page() + 1) + "/" + (menu.maxPage() + 1);
        graphics.drawString(font, page, 136 - font.width(page) / 2, 6, 0x404040, false);
    }
}
