package com.shinoow.abyssalcraft.platform.world.content.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
*///?}

/** Registers fog and sky of dimensions. */
public final class DimensionEffectsCompat {

    private DimensionEffectsCompat() {}

    /** Loader-neutral dimension-effects sink. */
    public interface Effects {
        void register(ResourceLocation key, DimensionSpecialEffects effects);
    }

    /** The callback fires inside the {@code RegisterDimensionSpecialEffectsEvent} with a sink. */
    public static void attach(IEventBus modBus, Consumer<Effects> registrar) {
        modBus.addListener((RegisterDimensionSpecialEffectsEvent event) ->
            registrar.accept(event::register));
    }
}
