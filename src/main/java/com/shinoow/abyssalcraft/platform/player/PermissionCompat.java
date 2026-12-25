package com.shinoow.abyssalcraft.platform.player;

import net.minecraft.commands.CommandSourceStack;

import java.util.function.Predicate;

//? if >=26.1 {
/*import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.Permissions;
*///?}

/** Who may use which command. */
public final class PermissionCompat {

    private PermissionCompat() {}

    /** The rule of a command for those who may use commands such as {@code /give}. */
    public static Predicate<CommandSourceStack> mayCheat() {
        //? if >=26.1 {
        /*return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
        *///?} else {
        return source -> source.hasPermission(2);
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
