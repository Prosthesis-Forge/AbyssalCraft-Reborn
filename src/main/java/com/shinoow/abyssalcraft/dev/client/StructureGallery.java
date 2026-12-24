package com.shinoow.abyssalcraft.dev.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

/** Every structure and every template of the mod, whole and cut open. */
final class StructureGallery {

    private static final int DISTANCE = 512;
    private static final int GROUND = -60;
    private static final int WAIT = 60;
    private static final int LARGEST = 200;

    private static BoundingBox shown;

    private StructureGallery() {}

    static List<Gallery.Picture> pictures() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.hideGui = true;
        MinecraftServer server = minecraft.getSingleplayerServer();
        ServerLevel level = server.overworld();
        server.execute(() -> {
            level.setDayTime(6000L);
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
            server.getPlayerList().getPlayers().forEach(player -> player.setGameMode(GameType.SPECTATOR));
        });
        List<Gallery.Picture> pictures = new ArrayList<>();
        RegistryCompat.registry(level, Registries.STRUCTURE).entrySet().stream()
            .filter(entry -> entry.getKey().location().getNamespace().equals(ModInfo.MOD_ID))
            .sorted(Comparator.comparing(entry -> entry.getKey().location()))
            .forEach(entry -> add(pictures, entry.getKey().location(), (world, site) -> generate(world, entry.getValue(), site)));
        server.getStructureManager().listTemplates().filter(id -> id.getNamespace().equals(ModInfo.MOD_ID)).sorted()
            .forEach(id -> add(pictures, id, (world, site) -> place(world, id, site)));
        return pictures;
    }

    private static void add(List<Gallery.Picture> pictures, ResourceLocation id, BiFunction<ServerLevel, BlockPos, BoundingBox> builder) {
        BlockPos site = new BlockPos(pictures.size() * DISTANCE, GROUND, 0);
        String name = id.getPath().replace('/', '-');
        pictures.add(new Gallery.Picture(name, WAIT, List.of(onServer((level, player) -> {
            player.teleportTo(level, site.getX(), 0.0D, site.getZ(), 0.0F, 90.0F);
            shown = builder.apply(level, site);
            if (shown == null) ModInfo.LOGGER.warn("No picture of {}", id);
            else look(level, player, 25.0F);
        }), () -> {})));
        pictures.add(new Gallery.Picture(name + "-open", WAIT, List.of(onServer((level, player) -> {
            if (shown == null) return;
            cut(level);
            look(level, player, 50.0F);
        }))));
    }

    private interface Task {
        void run(ServerLevel level, ServerPlayer player);
    }

    private static Runnable onServer(Task task) {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        return () -> server.execute(() -> task.run(server.overworld(), server.getPlayerList().getPlayers().get(0)));
    }

    /** Lets the game build the structure like in a new world. */
    private static BoundingBox generate(ServerLevel level, Structure structure, BlockPos site) {
        var generator = level.getChunkSource().getGenerator();
        StructureStart start = structure.generate(level.registryAccess(), generator, generator.getBiomeSource(),
            level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), new ChunkPos(site), 0, level,
            biome -> true);
        if (!start.isValid()) return null;
        BoundingBox box = start.getBoundingBox();
        ChunkPos.rangeClosed(new ChunkPos(new BlockPos(box.minX(), 0, box.minZ())), new ChunkPos(new BlockPos(box.maxX(), 0, box.maxZ())))
            .forEach(chunk -> {
                level.getChunk(chunk.x, chunk.z);
                start.placeInChunk(level, level.structureManager(), generator, level.getRandom(),
                    new BoundingBox(chunk.getMinBlockX(), LevelCompat.bottom(level), chunk.getMinBlockZ(),
                        chunk.getMaxBlockX(), LevelCompat.top(level), chunk.getMaxBlockZ()), chunk);
            });
        return box;
    }

    private static BoundingBox place(ServerLevel level, ResourceLocation id, BlockPos site) {
        StructureTemplate template = level.getStructureManager().getOrCreate(id);
        StructurePlaceSettings settings = new StructurePlaceSettings();
        template.placeInWorld(level, site, site, settings, RandomSource.create(0L), Block.UPDATE_CLIENTS);
        return template.getBoundingBox(settings, site);
    }

    /** Takes the upper part away. */
    private static void cut(ServerLevel level) {
        int height = shown.minY() + Math.max(2, (shown.maxY() - shown.minY()) / 3);
        for (BlockPos pos : BlockPos.betweenClosed(shown.minX(), height, shown.minZ(), shown.maxX(), shown.maxY(), shown.maxZ())) {
            if (!level.isEmptyBlock(pos)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void look(ServerLevel level, ServerPlayer player, float pitch) {
        Vec3i size = shown.getLength();
        double distance = Math.min(LARGEST, Math.sqrt(size.distSqr(Vec3i.ZERO)) * 0.85D + 3.0D);
        Vec3 view = Vec3.directionFromRotation(pitch, 35.0F).scale(distance);
        Vec3 middle = Vec3.atCenterOf(shown.getCenter()).subtract(view);
        player.teleportTo(level, middle.x, middle.y - player.getEyeHeight(), middle.z, 35.0F, pitch);
    }
}
