package com.shinoow.abyssalcraft.core.knowledge;

import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;

/** The item tags {@code research/<id>}. The name of an item in one of them stays hidden until the research is done. */
public final class ResearchItemTags {

    private static final String PREFIX = "research/";

    private ResearchItemTags() {}

    /** The path of the tag for a research. */
    public static String path(String research) {
        return PREFIX + research;
    }

    /** The research a tag stands for, or {@code null} for any other tag. */
    public static ResourceLocation research(ResourceLocation tag) {
        return tag.getNamespace().equals(ModInfo.MOD_ID) && tag.getPath().startsWith(PREFIX)
            ? ACRef.id(tag.getPath().substring(PREFIX.length())) : null;
    }
}
