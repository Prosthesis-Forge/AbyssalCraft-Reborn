package com.shinoow.abyssalcraft.platform;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
*///?}

/** Registers the mod's content in one registry. */
public final class ModRegistrar<T> {

    /** The entry that is being made right now. */
    private static ResourceLocation current;

    private final String modid;
    private final DeferredRegister<T> delegate;
    private final List<Supplier<? extends T>> entries = new ArrayList<>();
    private final List<String> names = new ArrayList<>();

    private ModRegistrar(ResourceKey<? extends Registry<T>> registry, String modid) {
        this.modid = modid;
        this.delegate = DeferredRegister.create(registry, modid);
    }

    /** Create a registrar for a vanilla registry key, e.g. {@code Registries.BLOCK}. */
    public static <T> ModRegistrar<T> of(ResourceKey<? extends Registry<T>> registry, String modid) {
        return new ModRegistrar<>(registry, modid);
    }

    /** Register an entry; the returned Supplier resolves after registration completes. */
    public <U extends T> Supplier<U> register(String name, Supplier<? extends U> factory) {
        Supplier<U> registered = delegate.register(name, () -> {
            current = ACRef.of(modid, name);
            return factory.get();
        });
        entries.add(registered);
        names.add(name);
        return registered;
    }

    /** The id of the entry whose factory runs right now. Later Minecraft versions want blocks and items to know it from the start. */
    public static ResourceLocation current() {
        return current;
    }

    /** Every entry, in the order of registration. */
    public List<Supplier<? extends T>> entries() {
        return Collections.unmodifiableList(entries);
    }

    /** The names of the entries, in the order of registration. */
    public List<String> names() {
        return Collections.unmodifiableList(names);
    }

    /** Attach to the MOD event bus (called once, from the registry aggregator). */
    public void attach(IEventBus modBus) {
        delegate.register(modBus);
    }
}
