package com.shinoow.abyssalcraft.content.knowledge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeSync;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeTopic;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.platform.player.AdvancementCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Records what players learn for the Necronomicon while they play. */
public final class KnowledgeHooks {

    private static final int ARTIFACT_INTERVAL = 20;
    private static final int BIOME_INTERVAL = 200;

    /** The advancements that count as knowledge besides those of the research. */
    private static final List<ResourceLocation> ADVANCEMENTS = Stream.of("root", "mine_abyssalnite", "mine_coralium",
        "shadow_gems", "mine_abyssal_coralium", "mine_abyssal_ores", "mine_dreadlands_ores", "dreadium", "ethaxium")
        .map(ACRef::id).toList();

    /** The ticks left until a player who joined, respawned or changed dimension gets all their knowledge sent. */
    private static final Map<UUID, Integer> SYNC_TIMERS = new HashMap<>();

    private KnowledgeHooks() {}

    public static void onLoggedIn(ServerPlayer player) {
        for (ResourceLocation id : ADVANCEMENTS) {
            if (AdvancementCompat.isDone(player, id)) onAdvancementEarned(player, id);
        }
        ResearchAdvancements.backfill(player);
        scheduleSync(player);
    }

    public static void onPlayerLoggedOut(ServerPlayer player) {
        SYNC_TIMERS.remove(player.getUUID());
    }

    public static void scheduleSync(ServerPlayer player) {
        SYNC_TIMERS.put(player.getUUID(), ACConfig.knowledgeSyncDelay.get());
    }

    public static void onPlayerTick(ServerPlayer player) {
        Integer remaining = SYNC_TIMERS.get(player.getUUID());
        if (remaining != null) {
            if (remaining > 1) {
                SYNC_TIMERS.put(player.getUUID(), remaining - 1);
            } else {
                SYNC_TIMERS.remove(player.getUUID());
                KnowledgeSync.full(player);
            }
        }
        if (player.tickCount % ARTIFACT_INTERVAL == 0) {
            Inventory inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                onArtifactAcquired(player, inventory.getItem(slot));
            }
        }
        if (player.tickCount % BIOME_INTERVAL == 0) {
            player.level().getBiome(player.blockPosition()).unwrapKey()
                .ifPresent(biome -> learn(player, KnowledgeTopic.BIOME, biome.location().toString()));
        }
    }

    public static void onEntityKilled(Player player, LivingEntity victim) {
        if (player instanceof ServerPlayer serverPlayer) {
            learn(serverPlayer, KnowledgeTopic.ENTITY,
                BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString());
        }
    }

    public static void onDimensionChanged(Player player, ResourceKey<Level> dimension) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        String id = dimension.location().toString();
        if (NecroData.of(player).learn(KnowledgeTopic.DIMENSION, id)) {
            KnowledgeContent.completeAvailable(serverPlayer, -1);
            KnowledgeSync.unlock(serverPlayer, KnowledgeTopic.DIMENSION, id);
        }
        scheduleSync(serverPlayer);
    }

    /** Opening a book of a tier completes the research of that tier. */
    public static void onBookOpened(ServerPlayer player, int bookType) {
        String whisper = "book/" + bookType;
        boolean isNew = NecroData.of(player).learn(KnowledgeTopic.WHISPER, whisper);
        int completed = KnowledgeContent.completeAvailable(player, bookType);
        if (isNew) KnowledgeSync.unlock(player, KnowledgeTopic.WHISPER, whisper);
        if (completed > 0 || ACConfig.syncDataOnBookOpening.get()) KnowledgeSync.full(player);
    }

    /** Records an advancement of the mod and tells whether it was one the Necronomicon knows. */
    public static boolean onAdvancementEarned(ServerPlayer player, ResourceLocation id) {
        if (ResearchAdvancements.recordGranted(player, id)) return true;
        if (!ADVANCEMENTS.contains(id)
            || !NecroData.of(player).learn(KnowledgeTopic.ADVANCEMENT, id.toString())) return false;
        KnowledgeSync.unlock(player, KnowledgeTopic.ADVANCEMENT, id.toString());
        KnowledgeSync.full(player);
        return true;
    }

    public static void onPlagueTick(ServerPlayer player, String plague) {
        learn(player, KnowledgeTopic.MISC, plague);
    }

    /** Records an item of the mod the player owns. */
    public static boolean onArtifactAcquired(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals(ModInfo.MOD_ID) && learn(player, KnowledgeTopic.ARTIFACT, id.toString());
    }

    public static boolean onPageStudied(ServerPlayer player, String page) {
        return learn(player, KnowledgeTopic.PAGE, page);
    }

    public static boolean onWhisper(ServerPlayer player, String whisper) {
        return learn(player, KnowledgeTopic.WHISPER, whisper);
    }

    /** Records an action the player started from the book. */
    public static boolean onAction(ServerPlayer player, String action) {
        return learn(player, KnowledgeTopic.MISC, "action/" + action);
    }

    /** Records something new, completes the research it unlocks and tells the client. */
    private static boolean learn(ServerPlayer player, KnowledgeTopic topic, String name) {
        if (!NecroData.of(player).learn(topic, name)) return false;
        KnowledgeContent.completeAvailable(player, -1);
        KnowledgeSync.unlock(player, topic, name);
        KnowledgeSync.full(player);
        return true;
    }
}
