package com.shinoow.abyssalcraft.core.registry;

import java.util.function.Supplier;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;

/** The particles of the mod. */
public final class ModParticles {

    private ModParticles() {}

    /** {@code minecraft:particle_type} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<ParticleType<?>> PARTICLES =
        ModRegistrar.of(Registries.PARTICLE_TYPE, ModInfo.MOD_ID);

    /**
     * Soft fading spark. {@code new SimpleParticleType(false){}} uses an anonymous subclass because the vanilla
     * constructor is {@code protected}.
     */
    public static final Supplier<SimpleParticleType> ABYSSAL_FX =
        PARTICLES.register("abyssal_fx", () -> new SimpleParticleType(false) {});

    /**
     * Blue ritual flame, spawned from ritual pedestals while an altar ceremony runs. A no-payload {@link
     * SimpleParticleType} emitted client-side by {@link
     * com.shinoow.abyssalcraft.content.ritual.client.ClientRitualEffects}.
     */
    public static final Supplier<SimpleParticleType> BLUE_FLAME =
        PARTICLES.register("blue_flame", () -> new SimpleParticleType(false) {});

    public static final Supplier<SimpleParticleType> PE_STREAM =
        PARTICLES.register("pe_stream", () -> new SimpleParticleType(false) {});
}
