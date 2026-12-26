package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.content.creature.misc.DimensionPortal;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.player.TeleportCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** The skies of the dimensions in every direction, the portals to them, a black hole and signs on the ground, drawn by shaders and without them. */
final class EffectGallery {

    private static final List<ResourceKey<Level>> DIMENSIONS =
        List.of(ACDimensions.ABYSSAL_WASTELAND, ACDimensions.DREADLANDS, ACDimensions.OMOTHOL, ACDimensions.DARK_REALM);
    private static final int TRAVEL = 300;
    private static final int TURN = 30;
    private static final int GROW = 80;
    private static final int WINDING_UP = 60;
    private static final int[] OMEN_COLORS = {0xB79CF2, 0xE0561E, 0x35D0A0};
    /** What happens in a sky three times a day is at its height at this time. */
    private static final long SIGHT = 8000L;
    private static final BlockPos PLACE = new BlockPos(72, 0, 72);
    private static final int LOWEST = 70;
    private static final float UP = -89.0F;
    private static final float HORIZON = -22.0F;
    private static final int DISTANCE = 11;
    private static final int GAP = 4;

    private static MinecraftServer server;

    private EffectGallery() {}

    static List<Gallery.Picture> pictures() {
        server = StructureGallery.prepare();
        List<Gallery.Picture> pictures = new ArrayList<>();
        for (ResourceKey<Level> dimension : DIMENSIONS) {
            String name = "sky-" + ACRef.of(dimension).getPath();
            pictures.add(picture(name + "-above", TRAVEL, player -> look(player, dimension, 0.0F, UP)));
            for (int side = 0; side < 4; side++) {
                float yaw = side * 90.0F;
                pictures.add(picture(name + "-" + side, TURN, player -> look(player, dimension, yaw, HORIZON)));
            }
        }
        things(pictures, "");
        pictures.add(picture("sky-omothol-plain", TRAVEL, player -> {
            ACConfig.shaders = () -> false;
            look(player, ACDimensions.OMOTHOL, 0.0F, HORIZON);
        }));
        things(pictures, "-plain");
        return pictures;
    }

    private static void things(List<Gallery.Picture> pictures, String suffix) {
        pictures.add(new Gallery.Picture("portals" + suffix, GROW, List.of(
            at(TRAVEL, player -> look(player, Level.OVERWORLD, 0.0F, 0.0F)), at(GROW, EffectGallery::openPortals), () -> {})));
        pictures.add(new Gallery.Picture("black_hole" + suffix, GROW, List.of(
            at(TRAVEL, player -> look(player, ACDimensions.OMOTHOL, 0.0F, 0.0F)), () -> {}, at(GROW, EffectGallery::openBlackHole), () -> {})));
        pictures.add(new Gallery.Picture("omens" + suffix, WINDING_UP, List.of(
            at(TRAVEL, player -> look(player, Level.OVERWORLD, 0.0F, 35.0F)), () -> {}, () -> {}, at(WINDING_UP, EffectGallery::mark), () -> {})));
    }

    private static Gallery.Picture picture(String name, int pause, Consumer<ServerPlayer> step) {
        return new Gallery.Picture(name, pause, List.of(at(pause, step)));
    }

    /** A step after which the picture is taken in so many ticks, always at the same time of the day. */
    private static Runnable at(int pause, Consumer<ServerPlayer> step) {
        return StructureGallery.onServer(player -> {
            server.getWorldData().overworldData().setGameTime(SIGHT - pause);
            step.accept(player);
        });
    }

    private static void look(ServerPlayer player, ResourceKey<Level> dimension, float yaw, float pitch) {
        ServerLevel level = server.getLevel(dimension);
        level.getChunk(PLACE);
        int ground = Math.max(LOWEST, level.getHeight(Heightmap.Types.WORLD_SURFACE, PLACE.getX(), PLACE.getZ()));
        player.setYRot(yaw);
        player.setXRot(pitch);
        TeleportCompat.teleport(player, level, PLACE.getX() + 0.5D, ground + 3.0D, PLACE.getZ() + 0.5D);
    }

    /** One portal to every dimension of the mod, and one to another. */
    private static void openPortals(ServerPlayer player) {
        ServerLevel level = ((ServerLevel) player.level());
        List<ResourceKey<Level>> destinations = new ArrayList<>(DIMENSIONS);
        destinations.add(Level.NETHER);
        BlockPos middle = player.blockPosition().south(DISTANCE);
        for (int index = 0; index < destinations.size(); index++) {
            DimensionPortal.open(MiscEntities.PORTAL.get(), level, middle.east((destinations.size() / 2 - index) * GAP), destinations.get(index));
        }
    }

    /** Three signs on the ground that are filled to different degrees. */
    private static void mark(ServerPlayer player) {
        for (int index = 0; index < 3; index++) {
            Omen.mark((ServerLevel) player.level(), player.position().add((index - 1) * GAP * -1.5D, 0.0D, GAP * 1.5D), 1.5D + index * 0.5D,
                WINDING_UP * (index + 3), OMEN_COLORS[index]);
        }
    }

    private static void openBlackHole(ServerPlayer player) {
        ServerLevel level = ((ServerLevel) player.level());
        Entity hole = MobSpawnCompat.create(MiscEntities.BLACK_HOLE.get(), level);
        hole.setPos(player.getX(), player.getEyeY(), player.getZ() + DISTANCE);
        level.addFreshEntity(hole);
    }
}
