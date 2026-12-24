package com.shinoow.abyssalcraft.core.client.font;

import com.shinoow.abyssalcraft.platform.ACRef;

import net.minecraft.resources.ResourceLocation;

/** The Aklo script, as a font for text components. */
public final class AkloFont {

    private AkloFont() {}

    /** The Aklo font id ({@code abyssalcraft:aklo}). */
    public static ResourceLocation location() {
        return ACRef.id("aklo");
    }
}
