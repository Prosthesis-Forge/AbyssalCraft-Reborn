package com.shinoow.abyssalcraft.core.world;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/** The destination that a player has set on a key or staff. */
public final class DimensionChoice {

    private static final String DESTINATION = "Destination";

    private DimensionChoice() {}

    /** The destination on the item, whether or not it can be reached from here. */
    public static Optional<DimensionData> stored(ItemStack stack) {
        DimensionDataRegistry registry = DimensionDataRegistry.instance();
        return registry.parse(ItemDataCompat.getString(stack, DESTINATION)).flatMap(registry::get);
    }

    /** The destination on the item if it is one of {@code choices}, or else the first of them. Null if there is none. */
    public static DimensionData current(ItemStack stack, List<DimensionData> choices) {
        return choices.isEmpty() ? null : choices.get(Math.max(0, index(stack, choices)));
    }

    /** Sets the item to the choice after the current one. Returns null if there is none. */
    public static DimensionData next(ItemStack stack, List<DimensionData> choices) {
        if (choices.isEmpty()) return null;
        DimensionData next = choices.get((index(stack, choices) + 1) % choices.size());
        ItemDataCompat.putString(stack, DESTINATION, ACRef.of(next.dimension()).toString());
        return next;
    }

    private static int index(ItemStack stack, List<DimensionData> choices) {
        return stored(stack).map(choices::indexOf).orElse(-1);
    }
}
