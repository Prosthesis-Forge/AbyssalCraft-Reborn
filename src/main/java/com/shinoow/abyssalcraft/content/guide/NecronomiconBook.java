package com.shinoow.abyssalcraft.content.guide;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/** The five Necronomicons in the order of their tiers. Each one has the pages of those before it. */
public enum NecronomiconBook {
    NECRONOMICON("necronomicon", "brown"),
    ABYSSAL_WASTELAND_NECRONOMICON("necronomicon_cor", "green"),
    DREADLANDS_NECRONOMICON("necronomicon_dre", "red"),
    OMOTHOL_NECRONOMICON("necronomicon_omt", "purple"),
    ABYSSALNOMICON("abyssalnomicon", "gray");

    private final ResourceLocation picture;
    private final String cover;

    NecronomiconBook(String picture, String cover) {
        this.picture = ACRef.id("textures/gui/" + picture + ".png");
        this.cover = cover;
    }

    /** The id of the item, which is also the one of the book in Patchouli. */
    public ResourceLocation id() {
        return ACRef.id(name().toLowerCase(Locale.ROOT));
    }

    /** The translation key of the title. */
    public String title() {
        return "item.abyssalcraft." + id().getPath();
    }

    /** The open book, on the mod's own screen. */
    public ResourceLocation picture() {
        return picture;
    }

    /** The colour of its cover in Patchouli. */
    public String cover() {
        return cover;
    }

    public boolean has(NecronomiconPage page) {
        return page.isIn(ordinal());
    }
}
