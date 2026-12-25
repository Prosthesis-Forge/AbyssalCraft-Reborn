package com.shinoow.abyssalcraft.platform.player;

import net.minecraft.commands.CommandSourceStack;

//? if >=26.1 {
/*import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.Permissions;
*///?}

/** Who may use which command. */
public final class PermissionCompat {

    private PermissionCompat() {}

    /** Whether the source may use commands such as {@code /give}. */
    public static boolean mayCheat(CommandSourceStack source) {
        //? if >=26.1 {
        /*return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        *///?} else {
        return source.hasPermission(2);
        //?}
    }

    /** The same source, allowed to use commands such as {@code /give}. */
    public static CommandSourceStack withCheats(CommandSourceStack source) {
        //? if >=26.1 {
        /*return source.withPermission(LevelBasedPermissionSet.forLevel(PermissionLevel.GAMEMASTERS));
        *///?} else {
        return source.withPermission(2);
        //?}
    }
}
