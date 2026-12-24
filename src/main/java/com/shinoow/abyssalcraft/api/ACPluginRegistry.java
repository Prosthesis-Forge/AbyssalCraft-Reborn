package com.shinoow.abyssalcraft.api;

import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeMap;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import com.shinoow.abyssalcraft.core.ModInfo;

/** The plugins of other mods and what they have registered. The registration ends when the first server starts. */
public final class ACPluginRegistry {

    /** What a kind of creature can be registered as. */
    public enum Role {
        SHOGGOTH_FOOD,
        DREAD_PLAGUE_IMMUNITY,
        DREAD_PLAGUE_CARRIER,
        CORALIUM_PLAGUE_IMMUNITY,
        CORALIUM_PLAGUE_CARRIER
    }

    private static final Map<ResourceLocation, IACPlugin> PLUGINS = new TreeMap<>();
    private static final Roles ROLES = new Roles();
    private static boolean closed;

    private ACPluginRegistry() {}

    /** Finds the plugins that are declared in {@code META-INF/services}. */
    public static void discover() {
        Iterator<IACPlugin> plugins = ServiceLoader.load(IACPlugin.class, Thread.currentThread().getContextClassLoader()).iterator();
        while (true) {
            try {
                if (!plugins.hasNext()) return;
                register(plugins.next());
            } catch (ServiceConfigurationError | RuntimeException error) {
                ModInfo.LOGGER.error("Unable to load a plugin", error);
            }
        }
    }

    /** Adds a plugin that is not declared as a service. */
    public static synchronized void register(IACPlugin plugin) {
        requireOpen();
        ResourceLocation id = Objects.requireNonNull(plugin.id(), "plugin id");
        if (PLUGINS.putIfAbsent(id, plugin) != null) throw new IllegalArgumentException("Two plugins are called " + id);
    }

    /** Registers a kind of creature without a plugin. */
    public static synchronized void register(Role role, ResourceLocation entity) {
        requireOpen();
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(entity)) throw new IllegalArgumentException("Unknown entity type " + entity);
        ROLES.add(role, entity);
    }

    /** Asks every plugin for its registrations. Nothing can be registered afterwards. */
    public static synchronized void publish() {
        if (closed) return;
        closed = true;
        ROLES.addAll(PLUGINS.values());
        if (!PLUGINS.isEmpty()) ModInfo.LOGGER.info("Plugins: {}", PLUGINS.keySet());
    }

    /** Whether a plugin has registered that kind of creature in the role. */
    public static boolean has(Role role, EntityType<?> type) {
        return ROLES.has(role, BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    private static void requireOpen() {
        if (closed) throw new IllegalStateException("Plugins can only register while the game starts");
    }

    /** The kinds of creatures in each role. */
    public static final class Roles {

        private final Map<Role, Set<ResourceLocation>> entities = new EnumMap<>(Role.class);

        public boolean has(Role role, ResourceLocation entity) {
            return entities.getOrDefault(role, Set.of()).contains(entity);
        }

        private void add(Role role, ResourceLocation entity) {
            entities.computeIfAbsent(role, unused -> new HashSet<>()).add(entity);
        }

        /** Adds what the plugins register. A plugin that fails or was made for another version adds nothing. */
        public void addAll(Collection<IACPlugin> plugins) {
            for (IACPlugin plugin : plugins) {
                if (plugin.apiVersion() != IACPlugin.API_VERSION) {
                    ModInfo.LOGGER.error("The plugin {} was made for version {} of the interface, not {}",
                        plugin.id(), plugin.apiVersion(), IACPlugin.API_VERSION);
                    continue;
                }
                Context context = new Context();
                try {
                    plugin.register(context);
                    context.added.entities.forEach((role, added) -> added.forEach(entity -> add(role, entity)));
                } catch (RuntimeException error) {
                    ModInfo.LOGGER.error("The plugin {} failed", plugin.id(), error);
                } finally {
                    context.open = false;
                }
            }
        }
    }

    /** Collects what one plugin registers. */
    private static final class Context implements ACPluginContext {

        private final Roles added = new Roles();
        private boolean open = true;

        private void add(Role role, EntityType<? extends LivingEntity> type) {
            if (!open) throw new IllegalStateException("A plugin can only register while it is asked to");
            added.add(role, BuiltInRegistries.ENTITY_TYPE.getKey(Objects.requireNonNull(type, "entityType")));
        }

        @Override
        public void registerShoggothFood(EntityType<? extends LivingEntity> type) {
            add(Role.SHOGGOTH_FOOD, type);
        }

        @Override
        public void registerDreadPlagueImmunity(EntityType<? extends LivingEntity> type) {
            add(Role.DREAD_PLAGUE_IMMUNITY, type);
        }

        @Override
        public void registerDreadPlagueCarrier(EntityType<? extends LivingEntity> type) {
            add(Role.DREAD_PLAGUE_CARRIER, type);
        }

        @Override
        public void registerCoraliumPlagueImmunity(EntityType<? extends LivingEntity> type) {
            add(Role.CORALIUM_PLAGUE_IMMUNITY, type);
        }

        @Override
        public void registerCoraliumPlagueCarrier(EntityType<? extends LivingEntity> type) {
            add(Role.CORALIUM_PLAGUE_CARRIER, type);
        }
    }
}
