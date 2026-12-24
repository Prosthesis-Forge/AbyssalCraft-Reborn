package com.shinoow.abyssalcraft.content.world.client;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Living things that do not belong in the Dark Realm smoulder there. */
public final class DarkRealmSmoke {

    private DarkRealmSmoke() {}

    public static void register() {
        ClientHooksCompat.queueClientTick(DarkRealmSmoke::tick);
    }

    private static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.isPaused() || player.level().dimension() != ACDimensions.DARK_REALM
            || !ACConfig.darkRealmSmokeParticles.get() || !ACConfig.particleEntity.get()) return;
        for (LivingEntity entity : player.level().getEntitiesOfClass(
                LivingEntity.class, player.getBoundingBox().inflate(32.0D), LivingEntity::isAlive)) {
            if (entity instanceof Player || CreatureKinds.isShadow(entity)) continue;
            entity.level().addParticle(ParticleTypes.SMOKE,
                entity.getX() + (entity.getRandom().nextDouble() - 0.5D) * entity.getBbWidth(),
                entity.getY() + entity.getRandom().nextDouble() * entity.getBbHeight(),
                entity.getZ() + (entity.getRandom().nextDouble() - 0.5D) * entity.getBbWidth(),
                0.0D, 0.0D, 0.0D);
        }
    }
}
