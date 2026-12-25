package com.shinoow.abyssalcraft.core.client.particle;

import com.shinoow.abyssalcraft.platform.client.SpriteParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;

/** A white spark that grows quickly and fades. */
public final class SparkParticle extends SpriteParticle {

    private final SpriteSet sprites;

    public SparkParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz,
                         SpriteSet sprites) {
        super(level, x, y, z, sprites);
        this.sprites = sprites;
        this.xd = vx * 0.1D;
        this.yd = vy * 0.1D;
        this.zd = vz * 0.1D;
        this.quadSize *= 0.75F;
        this.lifetime = (int) (8.0D / (Math.random() * 0.8D + 0.2D));
    }

    @Override
    public float getQuadSize(float partialTick) {
        return quadSize * Mth.clamp((age + partialTick) / lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteFromAge(sprites);
        this.alpha = Math.max(0.0F, 1.0F - (float) age / lifetime);
    }
}
