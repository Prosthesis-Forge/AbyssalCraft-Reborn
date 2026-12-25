package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;

import java.util.function.Consumer;
import java.util.function.Function;

//? if forge {
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
*///?}

/** Registers what draws the particles. */
public final class ParticleCompat {

    /** Creates one particle. The sprites are those of the particle's file. */
    @FunctionalInterface
    public interface Factory {
        SpriteParticle create(ClientLevel level, double x, double y, double z, double vx, double vy, double vz,
                              SpriteSet sprites);
    }

    /** Takes what draws the particles. */
    public static final class Drawings {

        private final RegisterParticleProvidersEvent event;

        private Drawings(RegisterParticleProvidersEvent event) {
            this.event = event;
        }

        public void register(SimpleParticleType type, Factory factory) {
            add(type, sprites -> (options, level, x, y, z, vx, vy, vz/*? if >=26.1 {*//*, random*//*?}*/) ->
                factory.create(level, x, y, z, vx, vy, vz, sprites));
        }

        /** The particle moves and glows like the flame of a torch. */
        public void flame(SimpleParticleType type) {
            add(type, FlameParticle.Provider::new);
        }

        private void add(ParticleType<SimpleParticleType> type,
                         Function<SpriteSet, ParticleProvider<SimpleParticleType>> provider) {
            event.registerSpriteSet(type, provider::apply);
        }
    }

    private ParticleCompat() {}

    public static void attach(IEventBus modBus, Consumer<Drawings> drawings) {
        modBus.addListener((RegisterParticleProvidersEvent event) -> drawings.accept(new Drawings(event)));
    }
}
