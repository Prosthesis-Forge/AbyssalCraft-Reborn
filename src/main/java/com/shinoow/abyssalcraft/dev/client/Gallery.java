package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import com.shinoow.abyssalcraft.platform.dev.client.ClientDevCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Shows one thing after the other in a new world, saves a picture of each and closes the game. A show runs when the
 * game starts with {@code -Dabyssalcraft.gallery.<name>=true}; {@code -Dabyssalcraft.gallery.only=<part of a name>}
 * leaves the other pictures out.
 */
public final class Gallery {

    /** The steps that lead to a picture, and how many ticks to wait after each of them. */
    record Picture(String name, int pause, List<Runnable> steps) {}

    private static final int WORLD_START = 60;
    private static final Map<String, Supplier<List<Picture>>> SHOWS = Map.of(
        "creatures", CreatureGallery::pictures,
        "items", ItemGallery::pictures,
        "landscapes", LandscapeGallery::pictures,
        "screens", ScreenGallery::pictures,
        "structures", StructureGallery::pictures);

    private final String show;
    private final Supplier<List<Picture>> source;
    private List<Picture> pictures;
    private boolean joined;
    private int ticks;
    private int picture;
    private int step;

    private Gallery(String show, Supplier<List<Picture>> source) {
        this.show = show;
        this.source = source;
    }

    public static void register() {
        SHOWS.forEach((show, pictures) -> {
            if (Boolean.getBoolean("abyssalcraft.gallery." + show)) {
                ClientHooksCompat.queueClientTick(new Gallery(show, pictures)::tick);
            }
        });
    }

    private void tick() {
        ClientDevCompat.hideWindow();
        Minecraft minecraft = Minecraft.getInstance();
        if (!joined) {
            if (!(ScreenCompat.current() instanceof TitleScreen)) return;
            joined = true;
            minecraft.getWindow().setWindowed(1600, 960);
            ClientDevCompat.createWorld("gallery", show.equals("structures") || show.equals("landscapes") ? WorldPresets.NORMAL : WorldPresets.FLAT);
        }
        if (minecraft.player == null || ++ticks < (pictures == null ? WORLD_START : pictures.get(picture).pause())) return;
        ticks = 0;
        if (pictures == null) {
            String only = System.getProperty("abyssalcraft.gallery.only", "");
            pictures = source.get().stream().filter(entry -> entry.name().contains(only)).toList();
        }
        Picture current = pictures.get(picture);
        if (step < current.steps().size()) {
            current.steps().get(step++).run();
            return;
        }
        ClientDevCompat.savePicture("%s_%02d_%s.png".formatted(show, picture, current.name()));
        step = 0;
        if (++picture < pictures.size()) return;
        ModInfo.LOGGER.info("Saved {} pictures of the {}", picture, show);
        minecraft.stop();
        picture = 0;
    }
}
