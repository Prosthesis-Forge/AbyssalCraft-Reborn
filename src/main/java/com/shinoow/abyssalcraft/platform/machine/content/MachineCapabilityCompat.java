package com.shinoow.abyssalcraft.platform.machine.content;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.core.machine.Machine;
*///?}

/** Offers the inventories of the machines to the pipes of other mods. On Forge every block entity of the mod does so. */
public final class MachineCapabilityCompat {

    private MachineCapabilityCompat() {}

    public static void attach(IEventBus modBus) {
        //? if >=1.21 {
        /*modBus.addListener((RegisterCapabilitiesEvent event) -> {
            for (Machine machine : Machines.ALL) {
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.blockEntity(), (blockEntity, side) ->
                    side == null ? new InvWrapper(blockEntity) : new SidedInvWrapper(blockEntity, side));
            }
        });
        *///?}
    }
}
