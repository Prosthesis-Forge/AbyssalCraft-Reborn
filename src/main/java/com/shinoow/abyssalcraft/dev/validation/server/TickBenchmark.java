package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformerBlockEntity;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformers;
import com.shinoow.abyssalcraft.content.tablet.StoneTabletStorage;
import com.shinoow.abyssalcraft.content.tablet.TabletItems;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Times one tick of every block entity and every creature of the mod, to compare a change with what was before it. The
 * creatures of the game itself are measured in the same way, as a yardstick.
 */
final class TickBenchmark extends StageFixture {

    /** Long enough that Java has also compiled what a block entity does only once in many ticks. */
    private static final int BLOCK_WARMUP = 400_000;
    private static final int BLOCK_TICKS = 40_000;
    private static final int CROWD = 20;
    private static final int CREATURE_WARMUP = 200;
    /** What the creatures of a measurement live through together, if none of them dies. */
    private static final int CREATURE_TICKS = 8000;
    private static final double LEASH = 40.0D;

    private TickBenchmark(ServerLevel level) {
        super(level);
    }

    static void blocks(ServerLevel level) {
        new TickBenchmark(level).blocks();
    }

    static void creatures(ServerLevel level) {
        new TickBenchmark(level).creatures();
    }

    /** The first round only warms up the code, or the first blocks would look slower than the others. */
    private void blocks() {
        for (boolean print : new boolean[] {false, true}) blocks(print);
    }

    private void blocks(boolean print) {
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof EntityBlock && isOurs(BuiltInRegistries.BLOCK.getKey(block).getNamespace())) {
                time(print, BuiltInRegistries.BLOCK.getKey(block).getPath(), block, () -> {});
            }
        }
        time(print, "energydepositioner/full_tablet", EnergyBlocks.ENERGY_DEPOSITIONER.get(), () -> put(0, fullTablet()));
        time(print, "state_transformer/full_tablet", StateTransformers.STATE_TRANSFORMER.get(), () -> put(0, fullTablet()));
        time(print, "state_transformer/extracting", StateTransformers.STATE_TRANSFORMER.get(), () -> {
            put(0, fullTablet());
            ((StateTransformerBlockEntity) level.getBlockEntity(pos)).setMode(StateTransformerBlockEntity.MODE_EXTRACT);
        });
        Block altar = EnergyBlocks.SACRIFICIAL_ALTARS.get(0).get();
        time(print, "sacrificialaltar/crowd", altar, () -> {
            for (int cow = 0; cow < CROWD; cow++) add(EntityType.COW, place(cow));
        });
        time(print, "sacrificialaltar/undead_crowd", altar, () -> {
            for (int zombie = 0; zombie < CROWD; zombie++) add(EntityType.ZOMBIE, place(zombie));
        });
    }

    /** Lets a block entity run by itself, with the clock of the world going on. */
    private void time(boolean print, String name, Block block, Runnable setup) {
        clean(() -> {
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            if (!(level.getBlockEntity(pos) instanceof TickingBlockEntity ticking)) return;
            setup.run();
            ServerLevelData clock = (ServerLevelData) level.getLevelData();
            long before = clock.getGameTime();
            try {
                run(ticking, clock, BLOCK_WARMUP);
                long start = System.nanoTime();
                run(ticking, clock, BLOCK_TICKS);
                double nanos = (System.nanoTime() - start) / (double) BLOCK_TICKS;
                if (print) System.out.printf("RR_PERF_BLOCK %s tick=%.0fns%n", name, nanos);
            } finally {
                clock.setGameTime(before);
                if (level.getBlockEntity(pos) instanceof Container container) container.clearContent();
            }
        });
    }

    private static void run(TickingBlockEntity block, ServerLevelData clock, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            clock.setGameTime(clock.getGameTime() + 1);
            block.serverTick();
        }
    }

    private void put(int slot, ItemStack stack) {
        ((Container) level.getBlockEntity(pos)).setItem(slot, stack);
    }

    private ItemStack fullTablet() {
        NonNullList<ItemStack> contents = NonNullList.withSize(StoneTabletStorage.INVENTORY_SIZE, new ItemStack(Items.COBBLESTONE, 64));
        ItemStack tablet = new ItemStack(TabletItems.STONE_TABLET.get());
        StoneTabletStorage.store(tablet, contents, 1000.0F, level.registryAccess());
        return tablet;
    }

    private void creatures() {
        LevelCompat.loadChunks(level, pos, 6);
        List<EntityType<?>> types = Stream.concat(Stream.of(EntityType.ZOMBIE, EntityType.COW, EntityType.SKELETON),
            BuiltInRegistries.ENTITY_TYPE.stream().filter(type -> isOurs(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace())))
            .toList();
        types.forEach(type -> time(false, type, CROWD));
        types.forEach(type -> time(true, type, 1));
        types.forEach(type -> time(true, type, CROWD));
    }

    private void time(boolean print, EntityType<?> type, int count) {
        Entity sample = MobSpawnCompat.create(type, level);
        if (!(sample instanceof Mob)) return;
        clean(() -> {
            // Undead must not burn. Dragons would fly against it.
            if (!sample.isNoGravity()) fill(FLOOR, FLOOR, Blocks.STONE);
            List<Entity> crowd = new ArrayList<>();
            for (int index = 0; index < count; index++) {
                @SuppressWarnings("unchecked")
                Entity creature = add((EntityType<? extends Mob>) type, place(index));
                crowd.add(creature);
            }
            round(crowd, CREATURE_WARMUP);
            long start = System.nanoTime();
            int ticks = round(crowd, CREATURE_TICKS / count);
            double micros = (System.nanoTime() - start) / 1.0E3D / Math.max(1, ticks);
            if (print) System.out.printf("RR_PERF_ENTITY %s/%d tick=%.1fus ticks=%d%n",
                BuiltInRegistries.ENTITY_TYPE.getKey(type), count, micros, ticks);
        });
    }

    /**
     * Lets a crowd live for some ticks. Who falls off the floor or flies away comes back, because farther away no chunks
     * are loaded. Tells how many ticks its creatures had together.
     */
    private int round(List<Entity> crowd, int ticks) {
        Vec3 home = Vec3.atBottomCenterOf(pos);
        int lived = 0;
        for (int tick = 0; tick < ticks; tick++) {
            for (Entity creature : crowd) {
                if (creature.isRemoved()) continue;
                tick(creature, 1);
                if (creature.distanceToSqr(home) > LEASH * LEASH) {
                    creature.setPos(home);
                    creature.resetFallDistance();
                }
                lived++;
            }
        }
        return lived;
    }

    /** Five in a row, four blocks apart. */
    private BlockPos place(int index) {
        return pos.offset(index % 5 * 4 - 8, 0, index / 5 * 4 - 8);
    }

    private static boolean isOurs(String namespace) {
        return namespace.equals(ModInfo.MOD_ID);
    }
}
