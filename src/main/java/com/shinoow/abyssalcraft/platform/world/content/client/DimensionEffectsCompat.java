package com.shinoow.abyssalcraft.platform.world.content.client;

import java.util.function.Consumer;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
*///?}

/** Registers the look of the sky of each dimension. The id is the {@code effects} of the dimension type. */
public final class DimensionEffectsCompat {

    private DimensionEffectsCompat() {}

    /** Loader-neutral dimension-effects sink. */
    public interface Effects {
        void register(ResourceLocation key, DimensionSpecialEffects effects);
    }

    /**
     * Attach the client dimension-effects listener to the MOD bus. The callback fires inside the
     * {@code RegisterDimensionSpecialEffectsEvent} with a fork-free sink.
     */
    public static void attach(IEventBus modBus, Consumer<Effects> registrar) {
        modBus.addListener((RegisterDimensionSpecialEffectsEvent event) ->
            registrar.accept(event::register));
    }
}
