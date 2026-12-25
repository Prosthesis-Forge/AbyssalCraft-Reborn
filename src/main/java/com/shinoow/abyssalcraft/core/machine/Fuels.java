package com.shinoow.abyssalcraft.core.machine;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** What a machine burns, and for how many ticks. */
public final class Fuels {

    private final Map<ResourceLocation, Integer> ticks = new LinkedHashMap<>();
    private ResourceLocation fluid;
    private int ticksOfFluid;
    private Map<Item, Integer> ticksOfItem;

    /** An item of this mod, or of another one when the id has a namespace. */
    public Fuels item(String id, int ticks) {
        this.ticks.put(id.indexOf(':') < 0 ? ACRef.id(id) : ACRef.parse(id), ticks);
        return this;
    }

    /** Anything that holds a fluid, with the ticks for each unit of it. */
    public Fuels fluid(String id, int ticks) {
        fluid = ACRef.id(id);
        ticksOfFluid = ticks;
        return this;
    }

    public boolean isFuel(ItemStack stack) {
        return ticks(stack) > 0;
    }

    /** How long one item of the stack burns, or 0. */
    public int ticks(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Integer ticks = items().get(stack.getItem());
        if (ticks != null) return ticks;
        return fluid == null ? 0 : MachineItemCompat.fluidAmount(stack, fluid) * ticksOfFluid;
    }

    /** One of every item that burns, and a bucket of the fluid. */
    public List<ItemStack> examples() {
        Stream<Item> bucket = fluid == null ? Stream.empty() : Stream.of(MachineItemCompat.bucket(fluid));
        return Stream.concat(ticks.keySet().stream().map(id -> BuiltInRegistries.ITEM.get(id)), bucket).map(ItemStack::new).toList();
    }

    /** The ticks for which one of each item burns. */
    public Map<Item, Integer> items() {
        if (ticksOfItem == null) {
            Map<Item, Integer> items = new HashMap<>();
            ticks.forEach((id, time) -> items.put(BuiltInRegistries.ITEM.get(id), time));
            ticksOfItem = items;
        }
        return ticksOfItem;
    }
}
