package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.dev.LevelDevCompat;
import com.shinoow.abyssalcraft.platform.dev.client.ClientDevCompat;
import com.shinoow.abyssalcraft.platform.player.TeleportCompat;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The nearest structure of every kind, laid bare if it is under the ground, and every template of the mod, whole and cut open. */
final class StructureGallery {

    private static final int DISTANCE = 512;
    private static final int SKY = 220;
    private static final int WAIT = 60;
    private static final int BUILD = 140;
    private static final int TRAVEL = 200;
    private static final int SEARCH = 60;
    private static final int MARGIN = 3;
    private static final int LARGEST = 200;

    private static ServerLevel level;
    private static BoundingBox shown;

    private StructureGallery() {}

    static List<Gallery.Picture> pictures() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientDevCompat.hideHud();
        minecraft.options.gamma().set(1.0D);
        MinecraftServer server = minecraft.getSingleplayerServer();
        server.execute(() -> {
            LevelDevCompat.setDayTime(server.overworld(), 6000L);
            LevelDevCompat.freeze(server);
            server.getPlayerList().getPlayers().forEach(player -> {
                player.setGameMode(GameType.SPECTATOR);
            });
        });
        List<Gallery.Picture> pictures = new ArrayList<>();
        RegistryCompat.entries(RegistryCompat.registry(server.overworld(), Registries.STRUCTURE))
            .filter(structure -> ACRef.of(structure.key()).getNamespace().equals(ModInfo.MOD_ID))
            .sorted(Comparator.comparing(structure -> ACRef.of(structure.key())))
            .forEach(structure -> add(pictures, ACRef.of(structure.key()), TRAVEL, () -> visit(server, structure)));
        StructureCompat.templates(server.overworld()).listTemplates().filter(id -> id.getNamespace().equals(ModInfo.MOD_ID)).sorted()
            .forEach(id -> {
                BlockPos site = new BlockPos(pictures.size() * DISTANCE, SKY, 0);
                add(pictures, id, BUILD, () -> place(server.overworld(), id, site));
            });
        return pictures;
    }

    /** @param builder sets the level and returns the place of what it built, or null */
    private static void add(List<Gallery.Picture> pictures, ResourceLocation id, int pause, Supplier<BoundingBox> builder) {
        String name = id.getPath().replace('/', '-');
        pictures.add(new Gallery.Picture(name, pause, List.of(onServer(player -> {
            shown = builder.get();
            if (shown == null) ModInfo.LOGGER.warn("No picture of {}", id);
            else look(player, 25.0F);
        }), () -> {})));
        pictures.add(new Gallery.Picture(name + "-open", WAIT, List.of(onServer(player -> {
            if (shown == null) return;
            cut();
            look(player, 50.0F);
        }))));
    }

    private static Runnable onServer(Consumer<ServerPlayer> task) {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        return () -> server.execute(() -> task.accept(server.getPlayerList().getPlayers().get(0)));
    }

    private static BoundingBox visit(MinecraftServer server, Holder<Structure> structure) {
        for (ServerLevel world : server.getAllLevels()) {
            var found = world.getChunkSource().getGenerator()
                .findNearestMapStructure(world, HolderSet.direct(structure), BlockPos.ZERO, SEARCH, false);
            if (found == null) continue;
            level = world;
            StructureStart start = level.getChunk(found.getFirst()).getStartForStructure(structure.value());
            uncover(start);
            ModInfo.LOGGER.info("{} is at {} in {}", ACRef.of(structure.unwrapKey().orElseThrow()), start.getBoundingBox(),
                ACRef.of(level.dimension()));
            return start.getBoundingBox();
        }
        return null;
    }

    /** Takes the ground away around the pieces of a structure that lies below it. */
    private static void uncover(StructureStart start) {
        BoundingBox box = start.getBoundingBox();
        BlockPos middle = box.getCenter();
        if (level.getHeight(Heightmap.Types.WORLD_SURFACE, middle.getX(), middle.getZ()) <= box.maxY() + 1) return;
        List<BoundingBox> pieces = start.getPieces().stream().map(StructurePiece::getBoundingBox).toList();
        for (int x = box.minX() - MARGIN; x <= box.maxX() + MARGIN; x++) {
            for (int z = box.minZ() - MARGIN; z <= box.maxZ() + MARGIN; z++) {
                for (int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z); y >= box.minY() - MARGIN; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (pieces.stream().noneMatch(piece -> piece.isInside(pos))) clear(pos);
                }
            }
        }
    }

    private static BoundingBox place(ServerLevel world, ResourceLocation id, BlockPos site) {
        level = world;
        StructureTemplate template = StructureCompat.template(StructureCompat.templates(level), id);
        StructurePlaceSettings settings = new StructurePlaceSettings();
        template.placeInWorld(level, site, site, settings, RandomSource.create(0L), Block.UPDATE_CLIENTS);
        return template.getBoundingBox(settings, site);
    }

    /** Takes the upper part away. */
    private static void cut() {
        int height = shown.minY() + Math.max(2, (shown.maxY() - shown.minY()) / 3);
        for (BlockPos pos : BlockPos.betweenClosed(shown.minX(), height, shown.minZ(), shown.maxX(), shown.maxY(), shown.maxZ())) {
            clear(pos);
        }
    }

    private static void clear(BlockPos pos) {
        if (!level.isEmptyBlock(pos)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void look(ServerPlayer player, float pitch) {
        Vec3i size = shown.getLength();
        double distance = Math.min(LARGEST, Math.sqrt(size.distSqr(Vec3i.ZERO)) * 0.85D + 3.0D);
        Vec3 view = Vec3.directionFromRotation(pitch, 35.0F).scale(distance);
        Vec3 middle = Vec3.atCenterOf(shown.getCenter()).subtract(view);
        player.setYRot(35.0F);
        player.setXRot(pitch);
        TeleportCompat.teleport(player, level, middle.x, middle.y - player.getEyeHeight(), middle.z);
    }
}
