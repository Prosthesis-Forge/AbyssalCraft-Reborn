package com.shinoow.abyssalcraft.content.transfer.client;

import com.shinoow.abyssalcraft.content.transfer.SpiritTabletMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class SpiritTabletScreen extends MenuScreenCompat<SpiritTabletMenu> {

    private Button subtypeButton;
    private Button componentsButton;

    public SpiritTabletScreen(SpiritTabletMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/spirit_tablet");
    }

    @Override
    protected void init() {
        super.init();
        subtypeButton = addRenderableWidget(Button.builder(Component.empty(), button -> press(0))
            .bounds(leftPos + 122, topPos + 36, 40, 20).build());
        componentsButton = addRenderableWidget(Button.builder(Component.empty(), button -> press(1))
            .bounds(leftPos + 122, topPos + 57, 40, 20).build());
        updateLabels();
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
    protected void drawLabels(Canvas canvas) {
        super.drawLabels(canvas);
        canvas.text(Component.translatable("gui.abyssalcraft.spirit_tablet.subtypes"), 8, 42, TEXT);
        canvas.text(Component.translatable("gui.abyssalcraft.spirit_tablet.components"), 8, 61, TEXT);
    }
}
