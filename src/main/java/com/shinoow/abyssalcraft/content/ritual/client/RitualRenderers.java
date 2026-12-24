package com.shinoow.abyssalcraft.content.ritual.client;

import java.util.function.Supplier;

import com.shinoow.abyssalcraft.content.creature.client.effect.PrimedODBRenderer;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.misc.PrimedODB;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.level.block.Block;

/** Draws the lit bombs as the blocks they were. */
public final class RitualRenderers {

    private RitualRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        renderers.register(MiscEntities.PRIMED_ODB.get(), drawnAs(RitualBlocks.OBLIVION_DEATHBOMB));
        renderers.register(MiscEntities.PRIMED_ODB_CORE.get(), drawnAs(RitualBlocks.ODB_CORE));
    }

    private static EntityRendererProvider<PrimedODB> drawnAs(Supplier<? extends Block> block) {
        return context -> new PrimedODBRenderer(context, block.get().defaultBlockState());
    }
}
