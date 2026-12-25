package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.knowledge.Milestones;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.player.AdvancementCompat;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

/** Checks that every advancement of the mod was loaded, and climbs a few steps of the progress tree. */
public final class ProgressFixture {

    private ProgressFixture() {}

    public static void run(ServerLevel level) {
        ServerPlayer player = PlayerDevCompat.climber(level);
        int loaded = 0;
        for (String folder : List.of("advancement", "advancements")) {
            for (ResourceLocation file : level.getServer().getResourceManager()
                    .listResources(folder, path -> path.getNamespace().equals(ModInfo.MOD_ID)).keySet()) {
                String path = file.getPath();
                String name = path.substring(folder.length() + 1, path.length() - ".json".length());
                require(AdvancementCompat.exists(player, ACRef.id(name)), "the advancement " + name + " was not loaded");
                loaded++;
            }
        }
        require(loaded > 48, "only " + loaded + " advancements were found");

        reach(player, "ritual_altar", () -> Milestones.ALTAR_BUILT.trigger(player, Map.of()));
        Milestones.RITUAL_PERFORMED.trigger(player, Map.of("ritual", "weather", "kind", "weather"));
        require(!isDone(player, "ritual_summon"), "any ritual counts as a summoning ritual");
        reach(player, "ritual_summon",
            () -> Milestones.RITUAL_PERFORMED.trigger(player, Map.of("ritual", "summon_asorah", "kind", "summon")));
        reach(player, "enter_chagaroth_lair", () -> Milestones.LAIR_OPENED.trigger(player, Map.of()));
        Milestones.BOSS_AWAKENED.trigger(player, Map.of("boss", "abyssalcraft:chagaroth"));
        require(!isDone(player, "locate_jzahar"), "any boss counts as J'zahar");
        reach(player, "locate_jzahar", () -> Milestones.BOSS_AWAKENED.trigger(player, Map.of("boss", "abyssalcraft:jzahar")));
        Mob victim = MobSpawnCompat.create(BossEntities.GATEKEEPER_MINION.get(), level);
        reach(player, "kill_gatekeeper_minion", () -> CriteriaTriggers.PLAYER_KILLED_ENTITY.trigger(player, victim,
            level.damageSources().playerAttack(player)));
        reach(player, "enter_omothol",
            () -> CriteriaTriggers.CHANGED_DIMENSION.trigger(player, Level.OVERWORLD, ACDimensions.OMOTHOL));
        System.out.println("RR_PROGRESS_OK advancements=" + loaded);
    }

    private static void reach(ServerPlayer player, String advancement, Runnable deed) {
        require(!isDone(player, advancement), advancement + " is done from the start");
        deed.run();
        require(isDone(player, advancement), advancement + " is not done");
    }

    private static boolean isDone(ServerPlayer player, String advancement) {
        return AdvancementCompat.isDone(player, ACRef.id(advancement));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_PROGRESS_FAIL " + message);
    }
}
