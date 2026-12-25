package com.shinoow.abyssalcraft.core.client.font;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.stream.Collectors;

/** The runes of Aklo, as a font. It has a rune for each Latin letter. */
public final class AkloFont {

    private static final ResourceLocation FONT = ACRef.id("aklo");

    private AkloFont() {}

    /** An id written in runes, one word for each part of it. In every language it reads the same. */
    public static MutableComponent write(ResourceLocation id) {
        String path = id.getPath().substring(id.getPath().lastIndexOf('/') + 1);
        String words = Arrays.stream(path.split("_")).filter(word -> !word.isEmpty())
            .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1)).collect(Collectors.joining(" "));
        return Component.literal(words).withStyle(style -> ScreenCompat.withFont(style, FONT));
    }
}
