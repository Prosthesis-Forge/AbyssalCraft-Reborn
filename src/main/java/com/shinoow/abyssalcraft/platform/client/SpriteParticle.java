package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;

//? if >=26.1 {
/*import net.minecraft.client.particle.SingleQuadParticle;
*///?} else {
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
//?}

/** A translucent particle that shows its sprites one after another. */
public abstract class SpriteParticle extends /*? if >=26.1 {*//*SingleQuadParticle*//*?} else {*/TextureSheetParticle/*?}*/ {

    protected SpriteParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D/*? if >=26.1 {*//*, sprites.first()*//*?}*/);
        setSpriteFromAge(sprites);
    }

    //? if >=26.1 {
    /*@Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }
    *///?} else {
    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
    //?}
}
