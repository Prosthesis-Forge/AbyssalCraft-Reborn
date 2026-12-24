package com.shinoow.abyssalcraft.content.creature.client.layers;

import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Draws glowing eyes from a texture of their own over the parent model. */
public class SimpleEyesLayer<T extends Entity, M extends EntityModel<T>> extends EyesLayer<T, M> {

    private final RenderType renderType;

    public SimpleEyesLayer(RenderLayerParent<T, M> parent, ResourceLocation eyesTexture) {
        super(parent);
        this.renderType = ModelRenderCompat.eyes(eyesTexture);
    }

    @Override
    public RenderType renderType() {
        return this.renderType;
    }
}
