package com.shinoow.abyssalcraft.content.ritual.behavior;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.BiomeMutationCompat;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.platform.data.SavedDataCompat;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.core.world.ACBiomes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

/** Persistent, bounded-work queue for the five large biome rituals. */
public final class BiomeRitualTasks extends SavedDataCompat {

    private static final String DATA_NAME = "abyssalcraft_biome_rituals";
    private static final int CHUNKS_PER_LEVEL_TICK = 1;
    private static final Set<ResourceKey<Biome>> DARKLANDS = Set.of(
        ACBiomes.DARKLANDS, ACBiomes.PLAINS, ACBiomes.FOREST,
        ACBiomes.HILLS, ACBiomes.MOUNTAINS);
    private static final Set<ResourceKey<Biome>> DREADLANDS = Set.of(
        ACBiomes.DREADLANDS, ACBiomes.DREADLANDS_FOREST,
        ACBiomes.DREADLANDS_MOUNTAINS, ACBiomes.DREADLANDS_OCEAN);
    private static final Set<ResourceKey<Biome>> PLAINS = Set.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
    private static final Set<ResourceKey<Biome>> FORESTS = Set.of(
        Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST,
        Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA);
    private static final Set<ResourceKey<Biome>> HILLS = Set.of(
        Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_GRAVELLY_HILLS,
        Biomes.MEADOW, Biomes.STONY_PEAKS);
    private static final Set<ResourceKey<Biome>> SNOWY_MOUNTAINS = Set.of(
        Biomes.SNOWY_SLOPES, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS, Biomes.GROVE);

    private final List<Task> tasks = new ArrayList<>();

    public static BiomeRitualTasks get(ServerLevel level) {
        return SavedDataCompat.getOrCreate(level, DATA_NAME, BiomeRitualTasks::new);
    }

    public static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) get(level).tick(level);
    }

    public void enqueue(Kind kind, BlockPos center, int configuredRange, ResourceKey<Biome> replacement) {
        int blockRadius = configuredRange * 8;
        int minChunkX = Math.floorDiv(center.getX() - blockRadius, 16);
        int maxChunkX = Math.floorDiv(center.getX() + blockRadius, 16);
        int minChunkZ = Math.floorDiv(center.getZ() - blockRadius, 16);
        int maxChunkZ = Math.floorDiv(center.getZ() + blockRadius, 16);
        tasks.add(new Task(kind, minChunkX, maxChunkX, minChunkZ, maxChunkZ,
            minChunkX, minChunkZ, replacement, center.getY(), levelVariant(center)));
        setDirty();
    }

    public int size() {
        return tasks.size();
    }

    public static int chunkRadius(int configuredRange) {
        return (configuredRange * 8 + 15) / 16;
    }

    public static boolean canStart(Kind kind, ServerLevel level, BlockPos center) {
        if ((kind == Kind.CURING || kind == Kind.PURGING) && level.dimension() == ACDimensions.DREADLANDS) {
            return false;
        }
        return scanNearby(level, center, key -> applies(kind, key));
    }

    public static ResourceKey<Biome> curingReplacement(ServerLevel level, BlockPos center) {
        for (int x = center.getX() - 24; x <= center.getX() + 24; x += 4) {
            for (int z = center.getZ() - 24; z <= center.getZ() + 24; z += 4) {
                ResourceKey<Biome> key = level.getBiome(new BlockPos(x, center.getY(), z)).unwrapKey().orElse(null);
                if (key != null && !DREADLANDS.contains(key) && key != ACBiomes.PURGED) return key;
            }
        }
        return null;
    }

    private void tick(ServerLevel level) {
        int processed = 0;
        for (Iterator<Task> iterator = tasks.iterator(); iterator.hasNext() && processed < CHUNKS_PER_LEVEL_TICK;) {
            Task task = iterator.next();
            task.process(level);
            processed++;
            if (task.done()) iterator.remove();
            setDirty();
        }
    }

    private static boolean scanNearby(ServerLevel level, BlockPos center,
                                      Predicate<ResourceKey<Biome>> predicate) {
        for (int x = center.getX() - 24; x <= center.getX() + 24; x += 4) {
            for (int z = center.getZ() - 24; z <= center.getZ() + 24; z += 4) {
                ResourceKey<Biome> key = level.getBiome(new BlockPos(x, center.getY(), z)).unwrapKey().orElse(null);
                if (key != null && predicate.test(key)) return true;
            }
        }
        return false;
    }

    private static boolean applies(Kind kind, ResourceKey<Biome> key) {
        return switch (kind) {
            case CLEANSING -> DARKLANDS.contains(key);
            case CORRUPTION -> PLAINS.contains(key) || FORESTS.contains(key)
                || HILLS.contains(key) || SNOWY_MOUNTAINS.contains(key);
            case INFESTING -> key == Biomes.SWAMP || key == Biomes.MANGROVE_SWAMP;
            case CURING, PURGING -> DREADLANDS.contains(key);
        };
    }

    private static ResourceKey<Biome> target(Task task, ResourceKey<Biome> key) {
        return switch (task.kind) {
            case CLEANSING -> key == ACBiomes.FOREST ? Biomes.FOREST
                : key == ACBiomes.HILLS ? Biomes.WINDSWEPT_HILLS
                : key == ACBiomes.MOUNTAINS ? Biomes.SNOWY_SLOPES : Biomes.PLAINS;
            case CORRUPTION -> FORESTS.contains(key) ? ACBiomes.FOREST
                : SNOWY_MOUNTAINS.contains(key) ? ACBiomes.MOUNTAINS
                : HILLS.contains(key) ? (task.variant ? ACBiomes.MOUNTAINS : ACBiomes.HILLS)
                : task.variant ? ACBiomes.PLAINS : ACBiomes.DARKLANDS;
            case INFESTING -> ACBiomes.CORALIUM_INFESTED_SWAMP;
            case CURING -> task.replacement;
            case PURGING -> ACBiomes.PURGED;
        };
    }

    private static boolean levelVariant(BlockPos center) {
        long hash = center.asLong() * 0x9E3779B97F4A7C15L;
        return (hash & 1L) == 0;
    }

    @Override
    public void saveData(DataWriter out) {
        DataWriter.ListWriter list = out.list("Tasks");
        tasks.forEach(task -> task.save(list.add()));
    }

    @Override
    public void loadData(DataReader in) {
        in.list("Tasks").forEach(entry -> tasks.add(Task.load(entry)));
    }

    public enum Kind {
        CLEANSING,
        CORRUPTION,
        INFESTING,
        CURING,
        PURGING
    }

    private static final class Task {

        private final Kind kind;
        private final int minChunkX;
        private final int maxChunkX;
        private final int minChunkZ;
        private final int maxChunkZ;
        private final ResourceKey<Biome> replacement;
        private final int sampleY;
        private final boolean variant;
        private int chunkX;
        private int chunkZ;

        private Task(Kind kind, int minChunkX, int maxChunkX, int minChunkZ, int maxChunkZ,
                     int chunkX, int chunkZ, ResourceKey<Biome> replacement, int sampleY, boolean variant) {
            this.kind = kind;
            this.minChunkX = minChunkX;
            this.maxChunkX = maxChunkX;
            this.minChunkZ = minChunkZ;
            this.maxChunkZ = maxChunkZ;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.replacement = replacement;
            this.sampleY = sampleY;
            this.variant = variant;
        }

        private void process(ServerLevel level) {
            LevelChunk chunk = level.getChunk(chunkX, chunkZ);
            boolean[][] columns = affectedColumns(level, chunk);
            boolean changed = BiomeMutationCompat.rewriteChunk(level, chunk,
                key -> applies(kind, key) ? target(this, key) : key);
            if (changed) {
                switch (kind) {
                    case CLEANSING -> change(level, chunk, columns, (state, pos) -> swap(DarklandsBlocks.CLEANSED, state));
                    case CORRUPTION -> change(level, chunk, columns, (state, pos) -> swap(DarklandsBlocks.CORRUPTED, state));
                    case INFESTING -> maybeGenerateAntimatter(level, chunk);
                    case CURING -> clearDreadCarriers(level, chunk);
                    case PURGING -> purge(level, chunk, columns);
                }
            }
            advance();
        }

        private boolean[][] affectedColumns(ServerLevel level, LevelChunk chunk) {
            boolean[][] affected = new boolean[16][16];
            int baseX = chunk.getPos().getMinBlockX();
            int baseZ = chunk.getPos().getMinBlockZ();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    ResourceKey<Biome> key = level.getBiome(new BlockPos(baseX + x, sampleY, baseZ + z))
                        .unwrapKey().orElse(null);
                    affected[x][z] = key != null && applies(kind, key);
                }
            }
            return affected;
        }

        private void advance() {
            if (++chunkZ > maxChunkZ) {
                chunkZ = minChunkZ;
                chunkX++;
            }
        }

        private boolean done() {
            return chunkX > maxChunkX;
        }

        private void save(DataWriter out) {
            out.putEnum("Kind", kind);
            out.putInt("MinX", minChunkX);
            out.putInt("MaxX", maxChunkX);
            out.putInt("MinZ", minChunkZ);
            out.putInt("MaxZ", maxChunkZ);
            out.putInt("X", chunkX);
            out.putInt("Z", chunkZ);
            out.putInt("SampleY", sampleY);
            out.putBoolean("Variant", variant);
            if (replacement != null) out.putString("Replacement", replacement.location().toString());
        }

        private static Task load(DataReader in) {
            ResourceKey<Biome> replacement = in.has("Replacement")
                ? ResourceKey.create(Registries.BIOME, ACRef.parse(in.getString("Replacement"))) : null;
            return new Task(in.getEnum("Kind", Kind.class, Kind.CLEANSING),
                in.getInt("MinX"), in.getInt("MaxX"), in.getInt("MinZ"), in.getInt("MaxZ"),
                in.getInt("X"), in.getInt("Z"), replacement, in.getInt("SampleY"), in.getBoolean("Variant"));
        }
    }

    /** What becomes of a block of the affected land; {@code null} leaves it. */
    private interface Change {

        @Nullable
        BlockState apply(BlockState state, BlockPos pos);
    }

    private static void change(ServerLevel level, LevelChunk chunk, boolean[][] columns, Change change) {
        LevelChunkSection[] sections = chunk.getSections();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int index = 0; index < sections.length; index++) {
            LevelChunkSection section = sections[index];
            if (section.hasOnlyAir()) continue;
            pos.set(chunk.getPos().getMinBlockX(), LevelCompat.bottom(level) + index * 16, chunk.getPos().getMinBlockZ());
            BlockPos corner = pos.immutable();
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                if (!columns[x][z]) continue;
                pos.setWithOffset(corner, x, y, z);
                BlockState changed = change.apply(section.getBlockState(x, y, z), pos);
                // Without a word to the neighbours, or half a door would remove the other half.
                if (changed != null) level.setBlock(pos, changed, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /** The blocks of the Darklands and what they are elsewhere. */
    private static final class DarklandsBlocks {

        private static final Map<Block, Block> CLEANSED = new IdentityHashMap<>();
        private static final Map<Block, Block> CORRUPTED = new IdentityHashMap<>();

        static {
            pair(DecoBlocks.DARKLANDS_GRASS, Blocks.GRASS_BLOCK);
            pair(BaseBlocks.DARKSTONE, Blocks.STONE);
            pair(BaseBlocks.DARKSTONE_SLAB, Blocks.STONE_SLAB);
            pair(BaseBlocks.DARKSTONE_BUTTON, Blocks.STONE_BUTTON);
            pair(BaseBlocks.DARKSTONE_PRESSURE_PLATE, Blocks.STONE_PRESSURE_PLATE);
            pair(BaseBlocks.DARKSTONE_COBBLESTONE, Blocks.COBBLESTONE);
            pair(BaseBlocks.DARKSTONE_COBBLESTONE_SLAB, Blocks.COBBLESTONE_SLAB);
            pair(BaseBlocks.DARKSTONE_COBBLESTONE_STAIRS, Blocks.COBBLESTONE_STAIRS);
            pair(BaseBlocks.DARKSTONE_COBBLESTONE_WALL, Blocks.COBBLESTONE_WALL);
            pair(BaseBlocks.DARKSTONE_BRICK, Blocks.STONE_BRICKS);
            pair(BaseBlocks.CHISELED_DARKSTONE_BRICK, Blocks.CHISELED_STONE_BRICKS);
            pair(BaseBlocks.CRACKED_DARKSTONE_BRICK, Blocks.CRACKED_STONE_BRICKS);
            pair(BaseBlocks.DARKSTONE_BRICK_SLAB, Blocks.STONE_BRICK_SLAB);
            pair(BaseBlocks.DARKSTONE_BRICK_STAIRS, Blocks.STONE_BRICK_STAIRS);
            pair(BaseBlocks.DARKLANDS_OAK_LOG, Blocks.OAK_LOG);
            pair(BaseBlocks.DARKLANDS_OAK_LEAVES, Blocks.OAK_LEAVES);
            pair(BaseBlocks.DARKLANDS_OAK_SAPLING, Blocks.OAK_SAPLING);
            pair(BaseBlocks.DARKLANDS_OAK_PLANKS, Blocks.OAK_PLANKS);
            pair(BaseBlocks.DARKLANDS_OAK_SLAB, Blocks.OAK_SLAB);
            pair(BaseBlocks.DARKLANDS_OAK_STAIRS, Blocks.OAK_STAIRS);
            pair(BaseBlocks.DARKLANDS_OAK_FENCE, Blocks.OAK_FENCE);
            pair(BaseBlocks.DARKLANDS_OAK_FENCE_GATE, Blocks.OAK_FENCE_GATE);
            pair(BaseBlocks.DARKLANDS_OAK_DOOR, Blocks.OAK_DOOR);
            pair(BaseBlocks.DARKLANDS_OAK_BUTTON, Blocks.OAK_BUTTON);
            pair(BaseBlocks.DARKLANDS_OAK_PRESSURE_PLATE, Blocks.OAK_PRESSURE_PLATE);
            CLEANSED.put(BaseBlocks.GLOWING_DARKSTONE_BRICKS.get(), Blocks.CHISELED_STONE_BRICKS);
            CLEANSED.put(OreBlocks.ABYSSALNITE_ORE.get(), Blocks.IRON_ORE);
        }

        private static void pair(Supplier<? extends Block> dark, Block plain) {
            CLEANSED.put(dark.get(), plain);
            CORRUPTED.put(plain, dark.get());
        }
    }

    @Nullable
    private static BlockState swap(Map<Block, Block> blocks, BlockState state) {
        Block target = blocks.get(state.getBlock());
        return target == null ? null : target.withPropertiesOf(state);
    }

    private static void clearDreadCarriers(ServerLevel level, LevelChunk chunk) {
        AABB area = chunkArea(level, chunk);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && EffectHooks.isDreadCarrier(entity))) entity.kill();
    }

    private static void purge(ServerLevel level, LevelChunk chunk, boolean[][] columns) {
        AABB area = chunkArea(level, chunk);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && !(entity instanceof Player))) entity.kill();
        BlockState stone = DecoBlocks.CALCIFIED_STONE.get().defaultBlockState();
        change(level, chunk, columns, (state, pos) -> {
            if (state.isAir() || state.hasBlockEntity() || state.getDestroySpeed(level, pos) < 0) return null;
            return state.getFluidState().isEmpty() && state.isCollisionShapeFullBlock(level, pos) ? stone : Blocks.AIR.defaultBlockState();
        });
    }

    private static void maybeGenerateAntimatter(ServerLevel level, LevelChunk chunk) {
        if (level.random.nextInt(12) != 0) return;
        int x = chunk.getPos().getMinBlockX() + 4 + level.random.nextInt(8);
        int z = chunk.getPos().getMinBlockZ() + 4 + level.random.nextInt(8);
        int y = Math.max(LevelCompat.bottom(level) + 4,
            Math.min(LevelCompat.top(level) - 5, 40 + level.random.nextInt(40)));
        BlockPos center = new BlockPos(x, y, z);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (dx * dx + dz * dz > 5) continue;
            BlockPos pos = center.offset(dx, 0, dz);
            if (level.getBlockState(pos).getDestroySpeed(level, pos) >= 0) {
                level.setBlock(pos, ModFluids.ANTIMATTER.block().defaultBlockState(), 2);
            }
        }
    }

    private static AABB chunkArea(ServerLevel level, LevelChunk chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        return new AABB(minX, LevelCompat.bottom(level), minZ,
            minX + 16, LevelCompat.top(level), minZ + 16);
    }
}
