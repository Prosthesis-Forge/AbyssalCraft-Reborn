package com.shinoow.abyssalcraft.content.material;

import com.shinoow.abyssalcraft.core.machine.Fuels;
import net.minecraft.world.item.Item;

import java.util.Map;

/** The materials that a furnace burns. */
public final class FurnaceFuels {

    private static final Fuels FUELS = new Fuels().item("methane", 10000);

    static {
        for (OreBlocks.Ore ore : OreBlocks.all()) {
            if ("abyssalnite".equals(ore.material())) FUELS.item(ore.id(), 12800);
        }
    }

    private FurnaceFuels() {}

    /** The ticks for which a furnace burns one of each item. */
    public static Map<Item, Integer> all() {
        return FUELS.items();
    }
}
