package com.shinoow.abyssalcraft.content.guide;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/** The five Necronomicons in the order of their tiers. Each one has the pages of those before it. */
public enum NecronomiconBook {
    NECRONOMICON("necronomicon"),
    ABYSSAL_WASTELAND_NECRONOMICON("necronomicon_cor"),
    DREADLANDS_NECRONOMICON("necronomicon_dre"),
    OMOTHOL_NECRONOMICON("necronomicon_omt"),
    ABYSSALNOMICON("abyssalnomicon");

    private final ResourceLocation picture;

    NecronomiconBook(String picture) {
        this.picture = ACRef.id("textures/gui/" + picture + ".png");
    }

    /** The id of the item. */
    public ResourceLocation id() {
        return ACRef.id(name().toLowerCase(Locale.ROOT));
    }

    /** The translation key of the title. */
    public String title() {
        return "item.abyssalcraft." + id().getPath();
    }

    /** The open book. */
    public ResourceLocation picture() {
        return picture;
    }

    public boolean has(NecronomiconPage page) {
        return page.isIn(ordinal());
    }
}
