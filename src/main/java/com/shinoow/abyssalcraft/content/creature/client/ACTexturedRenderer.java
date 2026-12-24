package com.shinoow.abyssalcraft.content.creature.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Draws a mob with a vanilla model and a texture of this mod. */
public class ACTexturedRenderer<T extends Mob> extends MobRenderer<T, EntityModel<T>> {

    private final ResourceLocation texture;

    public ACTexturedRenderer(EntityRendererProvider.Context context, EntityModel<T> model, float shadowRadius,
                              ResourceLocation texture) {
        super(context, model, shadowRadius);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }
}
