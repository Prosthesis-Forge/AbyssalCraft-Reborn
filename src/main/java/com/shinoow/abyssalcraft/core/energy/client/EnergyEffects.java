package com.shinoow.abyssalcraft.core.energy.client;

import com.shinoow.abyssalcraft.core.energy.disruption.Disruption;
import com.shinoow.abyssalcraft.core.energy.disruption.DisruptionHandler;
import com.shinoow.abyssalcraft.core.registry.ModParticles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** What a player sees of disruptions and of energy on its way. */
public final class EnergyEffects {

    private EnergyEffects() {}

    public static void disruption(String deity, String name, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Disruption disruption = DisruptionHandler.instance().find(name);
        if (level == null || minecraft.player == null || disruption == null
            || minecraft.player.distanceToSqr(Vec3.atCenterOf(pos)) > 4096.0D) return;
        minecraft.player.displayClientMessage(Component.translatable(
            "message.abyssalcraft.disruption", Component.translatable(disruption.translationKey())), false);
        for (int index = 0; index < 24; index++) {
            double angle = index * Math.PI * 2.0D / 24.0D;
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D,
                pos.getZ() + 0.5D, Math.cos(angle) * 0.08D, 0.04D, Math.sin(angle) * 0.08D);
        }
        level.playLocalSound(pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS,
            0.35F, deity.isEmpty() ? 0.8F : 0.65F, false);
    }

    public static void peStream(BlockPos from, BlockPos to) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || from.distManhattan(to) > 256) return;
        Vec3 delta = new Vec3(to.getX() - from.getX(), to.getY() - from.getY(), to.getZ() - from.getZ());
        double distance = delta.length();
        if (distance == 0.0D) return;
        Vec3 direction = delta.scale(1.0D / distance);
        int increment = switch (minecraft.options.particles().get()) {
            case ALL -> 1;
            case DECREASED -> 2;
            case MINIMAL -> 3;
        };
        for (int index = 0; index < distance * 15.0D; index += increment) {
            double offset = index / 15.0D;
            level.addParticle(ModParticles.PE_STREAM.get(),
                from.getX() + direction.x * offset + 0.5D,
                from.getY() + direction.y * offset + 0.5D,
                from.getZ() + direction.z * offset + 0.5D,
                direction.x * 0.1D, 0.15D, direction.z * 0.1D);
        }
    }

    private static int peStreamSampleCount(BlockPos from, BlockPos to, int increment) {
        if (increment < 1) return 0;
        double distance = Math.sqrt(to.distSqr(from));
        int samples = 0;
        for (int index = 0; index < distance * 15.0D; index += increment) samples++;
        return samples;
    }
}
