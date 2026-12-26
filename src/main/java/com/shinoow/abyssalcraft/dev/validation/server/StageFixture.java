package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.function.Consumer;

/** A check of creatures that need ground under their feet. They act on a stone floor high above the world. */
abstract class StageFixture {

    static final int FLOOR = 14;

    final ServerLevel level;
    /** The middle of the floor, where the feet are. */
    final BlockPos pos;

    StageFixture(ServerLevel level) {
        this.level = level;
        pos = new BlockPos(360, LevelCompat.top(level) - 40, 328);
    }

    /** Runs a check on a new floor and removes everything afterwards. */
    final void clean(Runnable check) {
        fill(-1, -1, Blocks.STONE);
        try {
            check.run();
        } finally {
            level.getEntities((Entity) null, new AABB(pos).inflate(64.0D, 32.0D, 64.0D)).forEach(Entity::discard);
            fill(-1, 16, Blocks.AIR);
        }
    }

    final void fill(int from, int to, Block block) {
        BlockPos.betweenClosed(pos.offset(-FLOOR, from, -FLOOR), pos.offset(FLOOR, to, FLOOR))
            .forEach(place -> change(place, block));
    }

    /**
     * Newer versions remember where one can walk, and forget it only when a block changes in a chunk that ticks. The
     * chunks of the stage are loaded but do not tick, so that they have to be told.
     */
    final void change(BlockPos place, Block block) {
        BlockState before = level.getBlockState(place);
        BlockState after = block.defaultBlockState();
        if (level.setBlock(place, after, Block.UPDATE_CLIENTS)) level.sendBlockUpdated(place, before, after, Block.UPDATE_CLIENTS);
    }

    /**
     * Minecraft 1.20.1 looks for new goals only when the ticks of the server and the id of the creature add up to an even
     * number. During the checks the server stands still, so only a creature with a fitting id would ever act.
     */
    final <T extends Mob> T add(EntityType<T> type, BlockPos place) {
        T creature = MobSpawnCompat.create(type, level);
        if ((level.getServer().getTickCount() + creature.getId()) % 2 != 0) creature = MobSpawnCompat.create(type, level);
        creature.setPos(place.getX() + 0.5D, place.getY(), place.getZ() + 0.5D);
        level.addFreshEntity(creature);
        return creature;
    }

    static void tick(Entity entity, int ticks) {
        for (int tick = 0; tick < ticks && !entity.isRemoved(); tick++) {
            entity.tickCount++;
            entity.tick();
        }
    }

    /** Changes something in the saved data of an entity. */
    static void load(Entity entity, Consumer<CompoundTag> change) {
        CompoundTag data = EntityDataCompat.save(entity);
        change.accept(data);
        EntityDataCompat.load(entity, data);
    }
}
