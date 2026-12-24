package com.shinoow.abyssalcraft.platform.client;

import java.util.function.Consumer;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
*///?}

/** Registers the sprite providers of particles. */
public final class ParticleCompat {

    private ParticleCompat() {}

    /** Loader-neutral sprite-particle-provider sink. */
    public interface Providers {
        <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type,
                                                            ParticleEngine.SpriteParticleRegistration<T> registration);
    }

    /**
     * Attach the client particle-provider listener to the MOD bus. The callback fires inside the
     * {@code RegisterParticleProvidersEvent} with a fork-free sink.
     */
    public static void attach(IEventBus modBus, Consumer<Providers> registrar) {
        modBus.addListener((RegisterParticleProvidersEvent event) ->
            registrar.accept(new Providers() {
                @Override
                public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type,
                                                                          ParticleEngine.SpriteParticleRegistration<T> registration) {
                    event.registerSpriteSet(type, registration);
                }
            }));
    }
}
