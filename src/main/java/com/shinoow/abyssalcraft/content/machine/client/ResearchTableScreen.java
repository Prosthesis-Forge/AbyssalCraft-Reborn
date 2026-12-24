package com.shinoow.abyssalcraft.content.machine.client;

import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTableMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Screen of the research table. */
public class ResearchTableScreen extends MenuScreenCompat<ResearchTableMenu> {

    public ResearchTableScreen(ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/research_table", 238);
        titleLabelY = 4;
        inventoryLabelY = imageHeight - 92;
    }

    @Override
    protected void drawLabels(Canvas canvas) {
        canvas.text(title, titleLabelX, titleLabelY, 0xE6D5A7);
        canvas.text(playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXT);
    }
}
