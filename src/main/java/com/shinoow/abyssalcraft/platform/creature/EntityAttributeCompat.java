package com.shinoow.abyssalcraft.platform.creature;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
*///?}

/** Registers the attributes of the mod's creatures. */
public final class EntityAttributeCompat {

    private EntityAttributeCompat() {}

    private record Entry(Supplier<? extends EntityType<? extends LivingEntity>> type,
                         Supplier<AttributeSupplier.Builder> attributes) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();

    /**
     * Record an attribute supplier to publish when the creation event fires. Both suppliers are
     * resolved lazily (inside the event), so this is safe to call before registries are frozen.
     */
    public static void register(Supplier<? extends EntityType<? extends LivingEntity>> type,
                                Supplier<AttributeSupplier.Builder> attributes) {
        ENTRIES.add(new Entry(type, attributes));
    }

    /** Attach the mod-bus listener that publishes every {@link #register}ed supplier. */
    public static void attach(IEventBus modBus) {
        modBus.addListener(EntityAttributeCompat::onCreate);
    }

    private static void onCreate(EntityAttributeCreationEvent event) {
        for (Entry e : ENTRIES) {
            event.put(e.type().get(), e.attributes().get().build());
        }
    }
}
