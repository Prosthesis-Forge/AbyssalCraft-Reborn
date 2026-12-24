package com.shinoow.abyssalcraft.content.material;

import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.core.machine.Fuels;

/** The materials that a furnace burns. */
public final class FurnaceFuels {

    private static final Fuels FUELS = new Fuels().item("methane", 10000);

    static {
        for (OreBlocks.Ore ore : OreBlocks.all()) {
            if ("abyssalnite".equals(ore.material())) FUELS.item(ore.id(), 12800);
        }
    }

    private FurnaceFuels() {}

    /** How long the item burns, or 0 if the mod does not say. */
    public static int ticks(ItemStack stack) {
        return FUELS.ticks(stack);
    }
}
