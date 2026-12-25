package com.shinoow.abyssalcraft.platform.fluid.client;

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.fluid.ModFluid;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
*///?}

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

/** Gives the fluids their textures. Before 26.1 the fluid types name them. */
public final class FluidRenderCompat {

    private FluidRenderCompat() {}

    public static void attach(IEventBus modBus) {
        //? if >=26.1 {
        /*modBus.addListener((RegisterFluidModelsEvent event) -> {
            for (ModFluid fluid : ModFluid.all()) {
                FluidModel.Unbaked model = new FluidModel.Unbaked(new Material(fluid.stillTexture()), new Material(fluid.flowingTexture()), null,
                    FluidTintSources.constant(0xFFFFFFFF));
                //? if >=26.4 {
                /^event.register(fluid.source().get(), model);
                ^///?} else {
                event.register(model, fluid.source().get(), fluid.flowing().get());
                //?}
            }
        });
        *///?}
    }
}
