package com.shinoow.abyssalcraft.content.creature.client;

import com.shinoow.abyssalcraft.content.creature.projectile.CoraliumArrow;
import com.shinoow.abyssalcraft.platform.ACRef;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Draws the coralium arrow. */
public class CoraliumArrowRenderer extends ArrowRenderer<CoraliumArrow> {

    private static final ResourceLocation TEXTURE = ACRef.id("textures/model/corarrow.png");

    public CoraliumArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(CoraliumArrow entity) {
        return TEXTURE;
    }
}
