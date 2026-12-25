package com.shinoow.abyssalcraft.core.client.particle;

import com.shinoow.abyssalcraft.platform.client.SpriteParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;

/** A coloured spark in a stream of energy. It hardly moves, and gets brighter while it fades. */
public final class EnergyParticle extends SpriteParticle {

    private static final int[] COLORS = {0x413FAA, 0x295930, 0x275087};

    private final SpriteSet sprites;
    private final int color;

    public EnergyParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz,
                          SpriteSet sprites) {
        super(level, x, y, z, sprites);
        this.sprites = sprites;
        this.color = COLORS[random.nextInt(COLORS.length)];
        this.lifetime = 20;
        this.quadSize *= 0.75F;
        this.xd *= 0.1D;
        this.yd *= 0.1D;
        this.zd *= 0.1D;
        update();
    }

    @Override
    public float getQuadSize(float partialTick) {
        return quadSize * Mth.clamp((age + partialTick) / lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (removed) return;
        this.xd *= 0.65D;
        this.yd *= 0.65D;
        this.zd *= 0.65D;
        if (random.nextInt(4) == 0 && age > 0) age--;
        update();
    }

    private void update() {
        setSpriteFromAge(sprites);
        float left = 1.0F - (float) age / lifetime;
        this.rCol = brighter(color >> 16 & 0xFF, left);
        this.gCol = brighter(color >> 8 & 0xFF, left);
        this.bCol = brighter(color & 0xFF, left);
        this.alpha = left;
    }

    private static float brighter(int channel, float left) {
        return Math.min(1.0F, channel / 255.0F * (1.5F - left));
    }
}
