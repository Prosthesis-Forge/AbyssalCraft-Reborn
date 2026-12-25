package com.shinoow.abyssalcraft.platform.client;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

//? if >=26.4 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?} else if >=26.1 {
/*import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
*///?} else {
import net.minecraft.client.renderer.item.ItemProperties;
//?}

//? if >=26.1 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
*///?}

//? if neoforge && <26.1 {
/*import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
*///?}

/** The numbers by which the picture of an item is chosen. */
public final class ItemPropertyCompat {

    @FunctionalInterface
    public interface Value {
        float of(ItemStack stack);
    }

    private record Property(String name, Value value, List<Supplier<? extends Item>> items) {}

    private static final List<Property> PROPERTIES = new ArrayList<>();
    private static final List<Supplier<? extends Item>> BOWS = new ArrayList<>();

    private ItemPropertyCompat() {}

    /** Each name once, with all items that use it. */
    @SafeVarargs
    public static void queue(String name, Value value, Supplier<? extends Item>... items) {
        PROPERTIES.add(new Property(name, value, List.of(items)));
    }

    /** An item that shows how far it is drawn, by the properties of the vanilla bow. */
    public static void queueBow(Supplier<? extends Item> bow) {
        BOWS.add(bow);
    }

    //? if >=26.1 {
    /*public static void attach(IEventBus modBus) {
        //? if >=26.4 {
        modBus.addListener((RegisterEvent event) -> event.register(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE,
            types -> PROPERTIES.forEach(property -> types.register(ACRef.id(property.name()), new ModelProperty(property).type()))));
        //?} else {
        /^modBus.addListener((RegisterRangeSelectItemModelPropertyEvent event) ->
            PROPERTIES.forEach(property -> event.register(ACRef.id(property.name()), new ModelProperty(property).type())));
        ^///?}
    }

    private static final class ModelProperty implements RangeSelectItemModelProperty {

        private final Property property;
        private final MapCodec<ModelProperty> type = MapCodec.unit(this);

        private ModelProperty(Property property) {
            this.property = property;
        }

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            return property.value().of(stack);
        }

        @Override
        public MapCodec<ModelProperty> type() {
            return type;
        }
    }
    *///?} else {
    public static void attach(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ItemPropertyCompat::register));
    }

    private static void register() {
        for (Property property : PROPERTIES) {
            for (Supplier<? extends Item> item : property.items()) {
                ItemProperties.register(item.get(), ACRef.id(property.name()),
                    (stack, level, holder, seed) -> property.value().of(stack));
            }
        }
        for (Supplier<? extends Item> bow : BOWS) {
            ItemProperties.register(bow.get(), ACRef.vanilla("pull"), (stack, level, holder, seed) ->
                holder != null && holder.getUseItem() == stack ? holder.getTicksUsingItem() / 20.0F : 0.0F);
            ItemProperties.register(bow.get(), ACRef.vanilla("pulling"), (stack, level, holder, seed) ->
                holder != null && holder.isUsingItem() && holder.getUseItem() == stack ? 1.0F : 0.0F);
        }
    }
    //?}
}
