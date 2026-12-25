package com.shinoow.abyssalcraft.content.creature;

import java.util.Map;

/** The creatures that the spawners of vanilla dungeons may hold, with their weights. */
public final class DungeonMobs {

    public static final Map<String, Integer> WEIGHTS = Map.of(
        "abyssalzombie", 150, "shadowcreature", 120, "depths_ghoul", 100, "shadowmonster", 100, "shadowbeast", 30,
        "antiabyssalzombie", 50, "antighoul", 50, "antiskeleton", 50, "antispider", 50, "antizombie", 50);

    private DungeonMobs() {}
}
