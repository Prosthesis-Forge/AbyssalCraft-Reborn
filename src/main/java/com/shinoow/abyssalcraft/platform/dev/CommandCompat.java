package com.shinoow.abyssalcraft.platform.dev;

import com.shinoow.abyssalcraft.dev.command.ACCommands;
import com.shinoow.abyssalcraft.platform.EventBuses;

//? if forge {
import net.minecraftforge.event.RegisterCommandsEvent;
//?} else {
/*import net.neoforged.neoforge.event.RegisterCommandsEvent;
*///?}

/** Registers commands. */
public final class CommandCompat {

    private CommandCompat() {}

    /** Subscribe the command-registration listener to the game/runtime event bus. */
    public static void attach() {
        EventBuses.game().addListener((RegisterCommandsEvent event) -> ACCommands.register(event.getDispatcher()));
    }
}
