package com.shinoow.abyssalcraft.platform.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.LevelChunk;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

//? if >=26.1 {
/*import net.minecraft.world.attribute.EnvironmentAttributes;
*///?}

/** The height limits and the chunks of a level. */
public final class LevelCompat {

    private LevelCompat() {}

    /** The lowest y that can hold a block. */
    public static int bottom(LevelHeightAccessor level) {
        return level./*? if >=26.1 {*//*getMinY*//*?} else {*/getMinBuildHeight/*?}*/();
    }

    /** The first y above the highest block. */
    public static int top(LevelHeightAccessor level) {
        return level./*? if >=26.1 {*//*getMaxY() + 1*//*?} else {*/getMaxBuildHeight()/*?}*/;
    }

    public static ChunkPos chunkPos(BlockPos pos) {
        //? if >=26.1 {
        /*return ChunkPos.containing(pos);
        *///?} else {
        return new ChunkPos(pos);
        //?}
    }

    /** The position of a chunk as one number. */
    public static long packed(ChunkPos chunk) {
        //? if >=26.1 {
        /*return chunk.pack();
        *///?} else {
        return chunk.toLong();
        //?}
    }

    /** The chunks of all blocks between two corners. */
    public static Stream<ChunkPos> chunksBetween(BlockPos from, BlockPos to) {
        return ChunkPos.rangeClosed(chunkPos(from), chunkPos(to));
    }

    /** Loads the chunk of {@code pos} and those around it. */
    public static List<LevelChunk> loadChunks(Level level, BlockPos pos, int radius) {
        return ChunkPos.rangeClosed(chunkPos(pos), radius).map(chunk -> level.getChunkAt(chunk.getWorldPosition())).toList();
    }

    /** The chunk of {@code pos} and those around it, as far as they are loaded. */
    public static Stream<LevelChunk> loadedChunks(Level level, BlockPos pos, int radius) {
        return ChunkPos.rangeClosed(chunkPos(pos), radius).map(chunk -> loadedChunk(level, chunk)).filter(Objects::nonNull);
    }

    @Nullable
    private static LevelChunk loadedChunk(Level level, ChunkPos chunk) {
        //? if >=26.1 {
        /*return level.getChunkSource().getChunkNow(chunk.x(), chunk.z());
        *///?} else {
        return level.getChunkSource().getChunkNow(chunk.x, chunk.z);
        //?}
    }

    /** Whether the entities of the chunk of {@code pos} can be found. */
    public static boolean areEntitiesLoaded(ServerLevel level, BlockPos pos) {
        return level.areEntitiesLoaded(packed(chunkPos(pos)));
    }

    /** Whether the chunk of {@code pos} and its neighbours are loaded. If not, they load for the next seconds. */
    public static boolean requestChunks(ServerLevel level, BlockPos pos) {
        if (loadedChunks(level, pos, 1).count() == 9) return true;
        //? if >=26.1 {
        /*level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, chunkPos(pos), 3);
        *///?} else {
        level.getChunkSource().addRegionTicket(TicketType.PORTAL, chunkPos(pos), 3, pos.immutable());
        //?}
        return false;
    }

    /** How much light, from 0 to 15, does not get through a block. */
    public static int lightLost(Level level, BlockPos pos) {
        //? if >=26.1 {
        /*return level.getBlockState(pos).getLightDampening();
        *///?} else {
        return level.getBlockState(pos).getLightBlock(level, pos);
        //?}
    }

    /** Whether it is night. Dimensions with a fixed time have neither day nor night. */
    public static boolean isNight(Level level) {
        //? if >=26.1 {
        /*return level.isDarkOutside();
        *///?} else {
        return level.isNight();
        //?}
    }

    public static boolean isDay(Level level) {
        //? if >=26.1 {
        /*return level.isBrightOutside();
        *///?} else {
        return level.isDay();
        //?}
    }

    /** How much of the moon shines, from 0 at new moon to 1 at full moon. */
    public static float moonBrightness(ServerLevel level, BlockPos pos) {
        //? if >=26.1 {
        /*return level.getMoonBrightness(pos);
        *///?} else {
        return level.getMoonBrightness();
        //?}
    }

    /** Whether the rules of the world let creatures change blocks. */
    public static boolean canMobsGrief(ServerLevel level) {
        //? if >=26.1 {
        /*return level.getGameRules().get(GameRules.MOB_GRIEFING);
        *///?} else {
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        //?}
    }

    /** Whether the rules of the world let creatures appear by themselves. */
    public static boolean canMobsSpawn(ServerLevel level) {
        //? if >=26.1 {
        /*return level.getGameRules().get(GameRules.SPAWN_MOBS);
        *///?} else {
        return level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
        //?}
    }

    /** Where new players appear. */
    public static BlockPos spawnPoint(ServerLevel level) {
        //? if >=26.1 {
        /*return level.getRespawnData().pos();
        *///?} else {
        return level.getSharedSpawnPos();
        //?}
    }

    /** Starts a new spell of weather for some time. */
    public static void setWeather(ServerLevel level, int ticks, boolean raining, boolean thundering) {
        int clear = raining ? 0 : ticks;
        int wet = raining ? ticks : 0;
        //? if >=26.1 {
        /*level.getServer().setWeatherParameters(clear, wet, raining, thundering);
        *///?} else {
        level.setWeatherParameters(clear, wet, raining, thundering);
        //?}
    }

    /** Whether water cannot last there, as in the Nether. */
    public static boolean isUltraWarm(Level level, BlockPos pos) {
        //? if >=26.1 {
        /*return level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos);
        *///?} else {
        return level.dimensionType().ultraWarm();
        //?}
    }
}
