package com.shinoow.abyssalcraft.content.machine.client;

import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStandMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Screen of the sequential brewing stand. */
public class BrewingStandScreen extends MenuScreenCompat<BrewingStandMenu> {

    private static final int[] BUBBLE_LENGTHS = {29, 24, 20, 16, 11, 6, 0};

    public BrewingStandScreen(BrewingStandMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/sequential_brewing_stand");
    }

    @Override
    protected void drawBackground(Canvas canvas) {
        super.drawBackground(canvas);
        picture(canvas, 60, 44, 176, 29, Math.min(18, (18 * menu.fuel() + 19) / 20), 4);
        int remaining = menu.brewTime();
        if (remaining == 0) return;
        picture(canvas, 97, 16, 176, 0, 9, (int) (28.0F * menu.brewProgress()));
        int bubbles = BUBBLE_LENGTHS[remaining / 2 % BUBBLE_LENGTHS.length];
        picture(canvas, 63, 43 - bubbles, 185, 29 - bubbles, 12, bubbles);
    }
}
