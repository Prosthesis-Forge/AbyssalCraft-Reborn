package com.shinoow.abyssalcraft.content.machine.client;

import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class CrystalBagScreen extends MenuScreenCompat<CrystalBagMenu> {

    public CrystalBagScreen(CrystalBagMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/crystalbag", 118 + menu.rows() * 18);
        inventoryLabelY = imageHeight - 98;
    }

    @Override
    protected void drawBackground(Canvas canvas) {
        int bottom = menu.rows() * 18 + 17;
        picture(canvas, 0, 0, 0, 0, imageWidth, bottom);
        picture(canvas, 0, bottom, 0, 160, imageWidth, 96);
    }
}
