package com.shinoow.abyssalcraft.content.energy.client;

import com.shinoow.abyssalcraft.content.energy.EnergyContainerMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class EnergyContainerScreen extends MenuScreenCompat<EnergyContainerMenu> {

    public EnergyContainerScreen(EnergyContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/energy_container");
    }

    @Override
    protected boolean isTitleCentered() {
        return true;
    }

    @Override
    protected void drawLabels(Canvas canvas) {
        super.drawLabels(canvas);
        middle(canvas, Component.literal(menu.potentialEnergy() + "/" + menu.maxPotentialEnergy() + " PE"), 20);
    }
}
