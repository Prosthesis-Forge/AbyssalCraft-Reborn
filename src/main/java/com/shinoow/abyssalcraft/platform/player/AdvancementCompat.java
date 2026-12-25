package com.shinoow.abyssalcraft.platform.player;

import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

//? if <1.21 {
import net.minecraft.advancements.Advancement;
//?} else {
/*import net.minecraft.advancements.AdvancementHolder;
*///?}

/** Reads and changes the advancements of a player by id. An id without an advancement counts as not done. */
public final class AdvancementCompat {

    private AdvancementCompat() {}

    public static boolean exists(ServerPlayer player, ResourceLocation id) {
        return find(player, id) != null;
    }

    public static boolean isDone(ServerPlayer player, ResourceLocation id) {
        var advancement = find(player, id);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    /** Gives or takes the whole advancement. */
    public static void setDone(ServerPlayer player, ResourceLocation id, boolean done) {
        var advancement = find(player, id);
        if (advancement == null) return;
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
        if (done) {
            progress.getRemainingCriteria().forEach(name -> player.getAdvancements().award(advancement, name));
        } else {
            progress.getCompletedCriteria().forEach(name -> player.getAdvancements().revoke(advancement, name));
        }
    }

    //? if <1.21 {
    private static Advancement find(ServerPlayer player, ResourceLocation id) {
        return player.level().getServer().getAdvancements().getAdvancement(id);
    }
    //?} else {
    /*private static AdvancementHolder find(ServerPlayer player, ResourceLocation id) {
        return player.level().getServer().getAdvancements().get(id);
    }
    *///?}
}
