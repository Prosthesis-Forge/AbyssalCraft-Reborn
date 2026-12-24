package com.shinoow.abyssalcraft.content.machine.client;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalMenu;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;

/** Shows the energies of the pedestal, each with the first letter of its name, in the order of the results below. */
public final class RendingPedestalScreen extends MenuScreenCompat<RendingPedestalMenu> {

    private static final ResourceLocation TEXTURE = ACRef.id("textures/gui/container/rending_pedestal.png");
    private static final int COLOR = 0x404040;

    private final List<RendingRecipe> energies;

    public RendingPedestalScreen(RendingPedestalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.energies = RendingRecipe.all(inventory.player.level());
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        String energy = menu.potentialEnergy() + "/" + RendingPedestalBlockEntity.MAX_ENERGY + " PE";
        graphics.drawString(font, energy, (imageWidth - font.width(energy)) / 2, 18, COLOR, false);
        for (int index = 0; index < Math.min(RendingPedestalBlockEntity.RESULTS, energies.size()); index++) {
            RendingRecipe recipe = energies.get(index);
            String letter = recipe.energyName().getString().substring(0, 1);
            graphics.drawString(font, letter + ": " + menu.stored(index) + "/" + recipe.amount(),
                55 + index % 2 * 53, 29 + index / 2 * 10, COLOR, false);
        }
    }
}
