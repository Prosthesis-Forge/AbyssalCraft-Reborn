package com.shinoow.abyssalcraft.platform.dev;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;

/** Sets the time and the rules of a world in which something is checked. */
public final class LevelDevCompat {

    private LevelDevCompat() {}

    public static long dayTime(ServerLevel level) {
        //? if >=26.1 {
        /*return level.getDefaultClockTime();
        *///?} else {
        return level.getDayTime();
        //?}
    }

    public static void setDayTime(ServerLevel level, long time) {
        //? if >=26.1 {
        /*level.dimensionType().defaultClock().ifPresent(clock -> level.clockManager().setTotalTicks(clock, time));
        *///?} else {
        level.setDayTime(time);
        //?}
    }

    /** Stops the time and the weather, and lets no creatures appear. */
    public static void freeze(MinecraftServer server) {
        GameRules rules = server.getGameRules();
        //? if >=26.1 {
        /*rules.set(GameRules.ADVANCE_TIME, false, server);
        rules.set(GameRules.ADVANCE_WEATHER, false, server);
        rules.set(GameRules.SPAWN_MOBS, false, server);
        *///?} else {
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        //?}
    }
}
