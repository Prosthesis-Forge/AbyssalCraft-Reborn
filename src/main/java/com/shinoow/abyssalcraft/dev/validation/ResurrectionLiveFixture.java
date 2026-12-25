package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.ritual.Ceremony;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.content.ritual.Rituals;
import com.shinoow.abyssalcraft.content.ritual.behavior.Resurrection;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.ItemNameCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class ResurrectionLiveFixture {

    private static final String ENTITY_NAME = "RR Resurrection Live Fixture";
    private static final String RESTART_PROBE = "__rr_resurrection_live_restart__";

    private ResurrectionLiveFixture() {}

    public enum Result {
        PENDING_RESTART,
        COMPLETE
    }

    public static Result run(MinecraftServer server) {
        ServerLevel level = server.overworld();
        NecromancyData snapshots = NecromancyData.get(level);
        NecromancyData.Entry restart = snapshots.find(RESTART_PROBE);
        if (restart != null) {
            require(restart.creature().contains("FixtureSaved"), "SavedData restart probe changed");
            snapshots.clearEntry(RESTART_PROBE);
            cleanup(level, LevelCompat.spawnPoint(level));
            System.out.println("RR_RESURRECTION_LIVE_FIXTURE_OK spawn=1 failureRetained=1 successCleared=1 restart=ok");
            return Result.COMPLETE;
        }

        BlockPos altar = LevelCompat.spawnPoint(level).above(2);
        Ceremony ceremony = ceremony(level, altar);
        String snapshotName = ENTITY_NAME;
        cleanup(level, altar);
        snapshots.clearEntry(snapshotName);
        snapshots.clearEntry(RESTART_PROBE);

        Mob source = MobSpawnCompat.create(EntityType.ZOMBIE, level);
        require(source != null, "unable to create source zombie");
        source.setCustomName(Component.literal(ENTITY_NAME));
        source.getPersistentData().putInt("Reanimations", 4);
        snapshots.storeData(snapshotName, EntityDataCompat.save(source), 1);
        Entity[] failedSpawn = new Entity[1];
        expectSpawnFailure(() -> Resurrection.perform(ceremony, times -> true, entity -> {
            failedSpawn[0] = entity;
            return false;
        }));
        require(failedSpawn[0] != null && failedSpawn[0].getType() == CommonEntities.GREATER_DREAD_SPAWN.get(),
            "forced degradation did not replace the deserialized entity");
        require(snapshots.find(snapshotName) != null,
            "failed addFreshEntity removed the snapshot");

        Resurrection.perform(ceremony, times -> true, level::addFreshEntity);
        require(snapshots.find(snapshotName) == null, "successful spawn retained the snapshot");
        require(ceremony.altar().getCenterItem().isEmpty(), "successful completion retained the ritual center");
        require(level.getEntitiesOfClass(Mob.class, new AABB(altar).inflate(8.0D),
            entity -> ENTITY_NAME.equals(entity.getName().getString())
                && entity.getType() == CommonEntities.GREATER_DREAD_SPAWN.get()).size() == 1,
            "successful addFreshEntity did not publish the degraded replacement");

        cleanup(level, altar);
        CompoundTag probe = new CompoundTag();
        probe.putString("id", "minecraft:zombie");
        probe.putBoolean("FixtureSaved", true);
        snapshots.storeData(RESTART_PROBE, probe, 0);
        System.out.println("RR_RESURRECTION_LIVE_FIXTURE_PENDING restart=required");
        return Result.PENDING_RESTART;
    }

    /** A ritual at an altar that is not in the world, with the name of the creature on it. */
    private static Ceremony ceremony(ServerLevel level, BlockPos pos) {
        RitualAltarBlockEntity altar = new RitualAltarBlockEntity(pos, RitualBlocks.RITUAL_ALTAR.get().defaultBlockState());
        ItemStack name = new ItemStack(Items.PAPER);
        ItemNameCompat.setCustomName(name, Component.literal(ENTITY_NAME));
        altar.setCenterItem(name);
        return new Ceremony(Rituals.get("resurrection"), level, altar, null, List.of());
    }

    private static void cleanup(ServerLevel level, BlockPos center) {
        for (Mob entity : level.getEntitiesOfClass(Mob.class, new AABB(center).inflate(16.0D),
            entity -> ENTITY_NAME.equals(entity.getName().getString()))) {
            entity.discard();
        }
    }

    private static void expectSpawnFailure(Runnable action) {
        try {
            action.run();
            throw new IllegalStateException("RR resurrection live fixture failed: failed spawn did not throw");
        } catch (IllegalStateException exception) {
            require(("Unable to spawn " + ENTITY_NAME).equals(exception.getMessage()),
                "failed spawn raised an unexpected exception: " + exception.getMessage());
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR resurrection live fixture failed: " + message);
    }
}
