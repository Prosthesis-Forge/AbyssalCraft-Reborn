package com.shinoow.abyssalcraft.content.creature.client;


import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.client.effect.BillboardRenderer;
import com.shinoow.abyssalcraft.content.creature.client.effect.CompassTentacleRenderer;
import com.shinoow.abyssalcraft.content.creature.client.effect.ImplosionRenderer;
import com.shinoow.abyssalcraft.content.creature.client.effect.PortalRenderer;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/** Renderers of the entities that are not creatures. */
public final class MiscRenderers {

    private MiscRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        billboard(renderers, MiscEntities.BLACK_HOLE.get(),
            ACRef.id("textures/model/black_hole.png"), 4.0F, 1.0F, 2.0F, true);
        renderers.register(MiscEntities.IMPLOSION.get(), ImplosionRenderer::new);
        renderers.register(MiscEntities.COMPASS_TENTACLE.get(), CompassTentacleRenderer::new);
        renderers.register(MiscEntities.PORTAL.get(), PortalRenderer::new);
        renderers.register(MiscEntities.SINGLE_PORTAL.get(), PortalRenderer::new);
        billboard(renderers, MiscEntities.POWERSTONE_TRACKER.get(),
            ACRef.id("textures/model/powerstone_tracker.png"), 0.5F, 1.0F, 0.0F, false);
        renderers.register(MiscEntities.SPIRIT_ITEM.get(), ItemEntityRenderer::new);
        renderers.register(MiscEntities.GATEKEEPER_ESSENCE.get(), ItemEntityRenderer::new);
    }

    private static void billboard(EntityRendererCompat.Renderers renderers, EntityType<?> type,
                                  ResourceLocation texture, float scale, float verticalScale, float rotationSpeed,
                                  boolean wobble) {
        renderers.register(type, ctx -> new BillboardRenderer<>(ctx, texture, scale, verticalScale, rotationSpeed,
            wobble));
    }
}
