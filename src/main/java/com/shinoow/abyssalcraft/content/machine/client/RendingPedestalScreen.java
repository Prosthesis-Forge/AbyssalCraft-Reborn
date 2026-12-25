package com.shinoow.abyssalcraft.content.machine.client;

import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalMenu;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/** Shows the energies of the pedestal, each with the first letter of its name, in the order of the results below. */
public final class RendingPedestalScreen extends MenuScreenCompat<RendingPedestalMenu> {

    private final List<RendingRecipe> energies;

    public RendingPedestalScreen(RendingPedestalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/rending_pedestal");
        this.energies = RendingRecipe.all(inventory.player.level());
    }

    @Override
    protected boolean isTitleCentered() {
        return true;
    }

    @Override
    protected void drawLabels(Canvas canvas) {
        super.drawLabels(canvas);
        middle(canvas, Component.literal(menu.potentialEnergy() + "/" + RendingPedestalBlockEntity.MAX_ENERGY + " PE"), 18);
        for (int index = 0; index < Math.min(RendingPedestalBlockEntity.RESULTS, energies.size()); index++) {
            RendingRecipe recipe = energies.get(index);
            String letter = recipe.energyName().getString().substring(0, 1);
            canvas.text(letter + ": " + menu.stored(index) + "/" + recipe.amount(),
                55 + index % 2 * 53, 29 + index / 2 * 10, TEXT);
        }
    }
}
