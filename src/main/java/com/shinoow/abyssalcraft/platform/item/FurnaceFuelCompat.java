package com.shinoow.abyssalcraft.platform.item;

import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import net.minecraft.world.item.Item;

import java.util.Map;
import java.util.function.Supplier;

//? if forge {
import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

//? if neoforge && <26.4 {
/*import com.shinoow.abyssalcraft.platform.EventBuses;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
*///?}

//? if >=26.4 {
/*import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import java.util.TreeSet;
*///?}

/** Lets furnaces burn items. From 26.4 on, the item names a number of the data pack as its burn time. */
public final class FurnaceFuelCompat {

    private FurnaceFuelCompat() {}

    /** @param fuels the ticks for which a furnace burns one of each item */
    public static void attach(IEventBus modBus, Supplier<Map<Item, Integer>> fuels) {
        //? if >=26.4 {
        /*modBus.addListener((ModifyDefaultComponentsEvent event) -> fuels.get().forEach((item, ticks) ->
            event.modify(item, (components, context, owner) -> components.set(DataComponents.COOKING_FUEL,
                new CookingFuel(ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, ACRef.id(burnTime(ticks))),
                    ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)))));
        *///?} else {
        EventBuses.game().addListener((FurnaceFuelBurnTimeEvent event) -> {
            Integer ticks = fuels.get().get(event.getItemStack().getItem());
            if (ticks != null) event.setBurnTime(ticks);
        });
        //?}
    }

    /** Writes the burn times, in which blast furnaces and smokers burn twice as fast like with vanilla's fuels. */
    public static void write(Datagen.Sink sink, Map<Item, Integer> fuels) {
        //? if >=26.4 {
        /*for (int ticks : new TreeSet<>(fuels.values())) {
            JsonObject divisor = new JsonObject();
            divisor.addProperty("type", "minecraft:conditional");
            divisor.addProperty("condition", "minecraft:block/fast_cooking");
            divisor.addProperty("on_true", "minecraft:cooking/fast_burn_time_reduction_factor");
            divisor.addProperty("on_false", "minecraft:cooking/normal_burn_time_reduction_factor");
            JsonObject time = new JsonObject();
            time.addProperty("type", "minecraft:div");
            time.addProperty("left", ticks);
            time.add("right", divisor);
            sink.json(Datagen.Kind.DATA, "context_int_provider/" + burnTime(ticks), time);
        }
        *///?}
    }

    //? if >=26.4 {
    /*private static String burnTime(int ticks) {
        return "cooking/time_" + ticks;
    }
    *///?}
}
