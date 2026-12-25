package com.shinoow.abyssalcraft.content.ritual.client;

import com.shinoow.abyssalcraft.content.creature.client.EffectPictures;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

/** Draws the lit bombs as the blocks they were. */
public final class RitualRenderers {

    private RitualRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        renderers.picture(MiscEntities.PRIMED_ODB.get(), 0.5F, EffectPictures.litBomb(RitualBlocks.OBLIVION_DEATHBOMB));
        renderers.picture(MiscEntities.PRIMED_ODB_CORE.get(), 0.5F, EffectPictures.litBomb(RitualBlocks.ODB_CORE));
    }
}
