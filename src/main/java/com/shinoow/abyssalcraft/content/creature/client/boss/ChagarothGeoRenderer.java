package com.shinoow.abyssalcraft.content.creature.client.boss;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

import com.shinoow.abyssalcraft.content.creature.boss.BossMob;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Draws Cha'garoth. */
public class ChagarothGeoRenderer extends GeoEntityRenderer<BossMob> {

    public ChagarothGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new ChagarothGeoModel());
    }

    @Override
    protected float getDeathMaxRotation(BossMob entity) {
        return 0.0F;
    }
}
