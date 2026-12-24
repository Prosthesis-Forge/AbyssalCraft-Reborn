package com.shinoow.abyssalcraft.content.energy.client;

import com.shinoow.abyssalcraft.content.energy.EnergyDepositionerMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public final class EnergyDepositionerScreen extends MenuScreenCompat<EnergyDepositionerMenu> {

    public EnergyDepositionerScreen(EnergyDepositionerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/energy_depositioner");
    }

    @Override
    protected boolean isTitleCentered() {
        return true;
    }

    @Override
    protected void drawBackground(Canvas canvas) {
        super.drawBackground(canvas);
        int progress = Math.round(menu.progress() * 24.0F);
        if (progress > 0) picture(canvas, 76, 38, 176, 14, progress + 1, 16);
    }

    @Override
    protected void drawLabels(Canvas canvas) {
        super.drawLabels(canvas);
        middle(canvas, Component.literal(menu.potentialEnergy() + "/" + menu.maxPotentialEnergy() + " PE"), 20);
        Component amplifier = menu.activeAmplifier() == null ? Component.translatable("gui.abyssalcraft.none")
            : Component.translatable("gui.abyssalcraft.necronomicon.patchouli.amplifier."
                + menu.activeAmplifier().name().toLowerCase(Locale.ROOT));
        middle(canvas, Component.translatable("gui.abyssalcraft.energy_depositioner.state",
            menu.tolerance(), menu.collectorCount(), amplifier), 60);
    }
}
