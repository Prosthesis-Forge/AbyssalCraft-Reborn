package com.shinoow.abyssalcraft.content.creature.client;

import com.shinoow.abyssalcraft.content.creature.client.model.DemonSheepModel;
import com.shinoow.abyssalcraft.content.creature.client.layers.DemonSheepWoolLayer;
import com.shinoow.abyssalcraft.content.creature.client.layers.DreadCarrierTentacleLayer;
import com.shinoow.abyssalcraft.content.creature.demon.DemonAnimal;
import com.shinoow.abyssalcraft.core.client.ModModelLayers;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class DemonSheepRenderer extends MobRenderer<DemonAnimal, DemonSheepModel<DemonAnimal>> {

    private final ResourceLocation texture;

    public DemonSheepRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                              ResourceLocation woolTexture) {
        super(context, new DemonSheepModel<>(context.bakeLayer(ModModelLayers.DEMON_SHEEP)), 0.7F);
        this.texture = texture;
        addLayer(new DemonSheepWoolLayer<>(this,
            new DemonSheepModel<>(context.bakeLayer(ModModelLayers.DEMON_SHEEP_FUR)), woolTexture));
        addLayer(new DreadCarrierTentacleLayer<>(this, 4.5F, 3.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(DemonAnimal entity) {
        return texture;
    }
}
