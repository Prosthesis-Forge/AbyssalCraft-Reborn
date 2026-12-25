package com.shinoow.abyssalcraft.core.energy.client;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shows how much Potential Energy the held item contains. */
public final class EnergyMeter {

    private EnergyMeter() {}

    public static void register() {
        ClientHooksCompat.queueOverlay("pe_meter", EnergyMeter::render);
    }

    private static void render(Canvas canvas) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            return;
        }
        ItemStack stack = heldEnergyItem(player);
        if (stack == null) {
            return;
        }
        IEnergyContainerItem energyItem = (IEnergyContainerItem) stack.getItem();
        int max = energyItem.getMaxEnergy(stack);
        if (max <= 0) {
            return;
        }
        float contained = energyItem.getContainedEnergy(stack);
        int x = 6;
        int y = 6;
        int barWidth = 80;
        int barHeight = 6;
        int filled = (int) (barWidth * Mth.clamp(contained / max, 0F, 1F));
        canvas.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0xFF000000);
        canvas.fill(x, y, x + barWidth, y + barHeight, 0xFF303030);
        canvas.fill(x, y, x + filled, y + barHeight, 0xFF00E0E0);
        canvas.shadowed(Component.literal("PE " + (int) contained + " / " + max), x, y + barHeight + 2, 0xFF00E0E0);
    }

    private static ItemStack heldEnergyItem(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof IEnergyContainerItem) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof IEnergyContainerItem) {
            return off;
        }
        return null;
    }
}
