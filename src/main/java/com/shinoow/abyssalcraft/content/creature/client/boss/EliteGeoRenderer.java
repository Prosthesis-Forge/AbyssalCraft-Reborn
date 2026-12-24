package com.shinoow.abyssalcraft.content.creature.client.boss;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Draws the elites. */
public class EliteGeoRenderer extends GeoEntityRenderer<EliteMob> {

    public EliteGeoRenderer(EntityRendererProvider.Context context, boolean glowingEyes,
                            EliteArmorGeoLayer.Mode armorMode, boolean skeletonGoliath,
                            boolean dreadCarrier, float carrierY) {
        super(context, new EliteGeoModel());
        if (glowingEyes) {
            addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));
        }
        if (armorMode == EliteArmorGeoLayer.Mode.DREADGUARD) {
            addRenderLayer(new EliteArmorGeoLayer(this, armorMode));
        }
        if (skeletonGoliath) {
            addRenderLayer(new BossHeldItemGeoLayer<>(this,
                BossHeldItemGeoLayer.Mode.SKELETON_GOLIATH));
        }
        if (skeletonGoliath || armorMode == EliteArmorGeoLayer.Mode.DREADGUARD) {
            withScale(1.5F);
        }
        if (dreadCarrier) {
            boolean dreadguard = armorMode == EliteArmorGeoLayer.Mode.DREADGUARD;
            float carrierZ = dreadguard ? 0.0F : 2.0F;
            addRenderLayer(new GeoDreadCarrierTentacleLayer<>(this, context.getModelSet(),
                0.0F, carrierY, carrierZ, dreadguard));
        }
    }
}
