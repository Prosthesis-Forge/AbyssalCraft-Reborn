package com.shinoow.abyssalcraft.content.ritual.behavior;

import javax.annotation.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.ritual.Ritual.Kind;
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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

/**
 * The land that the five biome rituals still have to change. They go on outwards from the altar, chunk by chunk, and wait
 * for chunks that are not loaded.
 */
public final class BiomeRitualTasks extends SavedDataCompat {

    private static final String DATA_NAME = "abyssalcraft_biome_rituals";
    /** How many chunks a tick looks at until it finds a loaded one, which it changes. */
    private static final int LOOKS_PER_TICK = 16;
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

    public void add(Kind kind, ServerLevel level, BlockPos center, int range) {
        int radius = range * 8;
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(center.offset(-radius, 0, -radius)),
            new ChunkPos(center.offset(radius, 0, radius))).collect(Collectors.toList());
        chunks.sort(Comparator.comparingDouble(chunk -> chunk.getMiddleBlockPosition(center.getY()).distSqr(center)));
        ArrayDeque<Long> waiting = new ArrayDeque<>();
        chunks.forEach(chunk -> waiting.add(chunk.toLong()));
        tasks.add(new Task(kind, center.immutable(), kind == Kind.CURING ? cured(level, center) : null, waiting));
        setDirty();
    }

    /** The chunks that still wait for a change. */
    public int size() {
        return tasks.stream().mapToInt(task -> task.waiting().size()).sum();
    }

    public static boolean canStart(Kind kind, ServerLevel level, BlockPos center) {
        if ((kind == Kind.CURING || kind == Kind.PURGING) && level.dimension() == ACDimensions.DREADLANDS) {
            return false;
        }
        return near(level, center, key -> applies(kind, key)) != null && (kind != Kind.CURING || cured(level, center) != null);
    }

    /** What the Dreadlands around a place were before, or null if they are all that is there. */
    private static ResourceKey<Biome> cured(ServerLevel level, BlockPos center) {
        return near(level, center, key -> !DREADLANDS.contains(key) && key != ACBiomes.PURGED);
    }

    private void tick(ServerLevel level) {
        if (tasks.isEmpty()) return;
        Task task = tasks.remove(0);
        if (task.goOn(level)) setDirty();
        if (!task.waiting().isEmpty()) tasks.add(task);
    }

    private static ResourceKey<Biome> near(ServerLevel level, BlockPos center, Predicate<ResourceKey<Biome>> wanted) {
        for (int x = -24; x <= 24; x += 4) {
            for (int z = -24; z <= 24; z += 4) {
                ResourceKey<Biome> key = level.getBiome(center.offset(x, 0, z)).unwrapKey().orElse(null);
                if (key != null && wanted.test(key)) return key;
            }
        }
        return null;
    }

    private static boolean applies(Kind kind, ResourceKey<Biome> key) {
        return switch (kind) {
            case CLEANSING -> DARKLANDS.contains(key);
            case CORRUPTION -> PLAINS.contains(key) || FORESTS.contains(key)
                || HILLS.contains(key) || SNOWY_MOUNTAINS.contains(key);
            case INFESTING -> key == Biomes.SWAMP || key == Biomes.MANGROVE_SWAMP;
            case CURING, PURGING -> DREADLANDS.contains(key);
            default -> throw new IllegalArgumentException(kind + " changes no biome");
        };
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

    /**
     * What a ritual still has to do.
     *
     * @param cured   the biome that the ritual of curing brings back, or null
     * @param waiting the chunks that are left
     */
    private record Task(Kind kind, BlockPos center, ResourceKey<Biome> cured, ArrayDeque<Long> waiting) {

        /** Changes one chunk, or returns false if none of the next ones is loaded. */
        private boolean goOn(ServerLevel level) {
            for (int looks = Math.min(LOOKS_PER_TICK, waiting.size()); looks > 0; looks--) {
                long pos = waiting.removeFirst();
                LevelChunk chunk = level.getChunkSource().getChunkNow(ChunkPos.getX(pos), ChunkPos.getZ(pos));
                if (chunk != null) {
                    change(level, chunk);
                    return true;
                }
                waiting.addLast(pos);
            }
            return false;
        }

        private void change(ServerLevel level, LevelChunk chunk) {
            boolean[][] columns = affectedColumns(level, chunk);
            if (!BiomeMutationCompat.rewriteChunk(level, chunk, key -> applies(kind, key) ? target(key) : key)) return;
            switch (kind) {
                case CLEANSING -> changeBlocks(level, chunk, columns, (state, pos) -> swap(DarklandsBlocks.CLEANSED, state));
                case CORRUPTION -> changeBlocks(level, chunk, columns, (state, pos) -> swap(DarklandsBlocks.CORRUPTED, state));
                case INFESTING -> maybeGenerateAntimatter(level, chunk);
                case CURING -> clearDreadCarriers(level, chunk);
                case PURGING -> purge(level, chunk, columns);
                default -> { }
            }
        }

        private boolean[][] affectedColumns(ServerLevel level, LevelChunk chunk) {
            boolean[][] affected = new boolean[16][16];
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    ResourceKey<Biome> key = level.getBiome(chunk.getPos().getBlockAt(x, center.getY(), z)).unwrapKey().orElse(null);
                    affected[x][z] = key != null && applies(kind, key);
                }
            }
            return affected;
        }

        private ResourceKey<Biome> target(ResourceKey<Biome> key) {
            return switch (kind) {
                case CLEANSING -> key == ACBiomes.FOREST ? Biomes.FOREST
                    : key == ACBiomes.HILLS ? Biomes.WINDSWEPT_HILLS
                    : key == ACBiomes.MOUNTAINS ? Biomes.SNOWY_SLOPES : Biomes.PLAINS;
                case CORRUPTION -> FORESTS.contains(key) ? ACBiomes.FOREST
                    : SNOWY_MOUNTAINS.contains(key) ? ACBiomes.MOUNTAINS
                    : HILLS.contains(key) ? (isOdd() ? ACBiomes.MOUNTAINS : ACBiomes.HILLS)
                    : isOdd() ? ACBiomes.PLAINS : ACBiomes.DARKLANDS;
                case INFESTING -> ACBiomes.CORALIUM_INFESTED_SWAMP;
                case CURING -> cured;
                default -> ACBiomes.PURGED;
            };
        }

        /** Half of all altars bring one kind of Darklands, the others another. */
        private boolean isOdd() {
            return (center.asLong() * 0x9E3779B97F4A7C15L & 1L) == 0;
        }

        private void save(DataWriter out) {
            out.putEnum("Kind", kind);
            out.putPos("Center", center);
            if (cured != null) out.putString("Cured", cured.location().toString());
            out.putLongs("Waiting", waiting.stream().mapToLong(Long::longValue).toArray());
        }

        private static Task load(DataReader in) {
            ArrayDeque<Long> waiting = new ArrayDeque<>();
            for (long pos : in.getLongs("Waiting")) waiting.add(pos);
            return new Task(in.getEnum("Kind", Kind.class, Kind.CLEANSING), in.getPos("Center"),
                in.has("Cured") ? ResourceKey.create(Registries.BIOME, ACRef.parse(in.getString("Cured"))) : null, waiting);
        }
    }

    /** What becomes of a block of the affected land; {@code null} leaves it. */
    private interface Change {

        @Nullable
        BlockState apply(BlockState state, BlockPos pos);
    }

    private static void changeBlocks(ServerLevel level, LevelChunk chunk, boolean[][] columns, Change change) {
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
        changeBlocks(level, chunk, columns, (state, pos) -> {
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
