package com.shinoow.abyssalcraft.content.creature.client.mob;

import com.shinoow.abyssalcraft.content.creature.client.boss.GeoDreadCarrierTentacleLayer;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyHostileMob;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class LegacyDreadGeoRenderer extends GeoEntityRenderer<LegacyHostileMob> {

    public LegacyDreadGeoRenderer(EntityRendererProvider.Context context, float modelScale,
                                  float tentacleX, float tentacleY, float tentacleZ,
                                  boolean headItems) {
        super(context, new LegacyGeoModel());
        this.shadowRadius = 0.5F;
        if (modelScale != 1.0F) withScale(modelScale);
        addRenderLayer(new GeoDreadCarrierTentacleLayer<>(this, context.getModelSet(),
            tentacleX, tentacleY, tentacleZ));
        if (headItems) addRenderLayer(new LegacyHeadItemGeoLayer(this, "head"));
    }
}