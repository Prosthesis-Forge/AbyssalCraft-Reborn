package com.shinoow.abyssalcraft.dev.validation;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

import com.shinoow.abyssalcraft.api.ACPluginContext;
import com.shinoow.abyssalcraft.api.ACPluginRegistry.Role;
import com.shinoow.abyssalcraft.api.ACPluginRegistry.Roles;
import com.shinoow.abyssalcraft.api.IACPlugin;
import com.shinoow.abyssalcraft.platform.ACRef;

/** Checks that a plugin which fails or was made for another version changes nothing. */
public final class ACPluginSelfTest {

    private ACPluginSelfTest() {}

    public static void run() {
        ACPluginContext[] kept = new ACPluginContext[1];
        Roles roles = new Roles();
        roles.addAll(List.of(
            plugin("good", IACPlugin.API_VERSION, context -> {
                kept[0] = context;
                context.registerShoggothFood(EntityType.COW);
                context.registerDreadPlagueCarrier(EntityType.PIG);
            }),
            plugin("old", IACPlugin.API_VERSION + 1, context -> context.registerDreadPlagueImmunity(EntityType.CHICKEN)),
            plugin("broken", IACPlugin.API_VERSION, context -> {
                context.registerCoraliumPlagueCarrier(EntityType.RABBIT);
                throw new IllegalStateException("this failure belongs to a test");
            })));
        require(roles.has(Role.SHOGGOTH_FOOD, ACRef.vanilla("cow")) && roles.has(Role.DREAD_PLAGUE_CARRIER, ACRef.vanilla("pig")),
            "a plugin was ignored");
        require(!roles.has(Role.DREAD_PLAGUE_IMMUNITY, ACRef.vanilla("chicken")), "a plugin for another version was asked");
        require(!roles.has(Role.CORALIUM_PLAGUE_CARRIER, ACRef.vanilla("rabbit")), "a plugin that failed changed something");
        try {
            kept[0].registerShoggothFood(EntityType.SHEEP);
        } catch (IllegalStateException expected) {
            return;
        }
        throw new IllegalStateException("RR_PLUGIN_FAIL a plugin registered something too late");
    }

    private static IACPlugin plugin(String name, int version, Consumer<ACPluginContext> registration) {
        return new IACPlugin() {
            @Override
            public ResourceLocation id() {
                return ACRef.id(name);
            }

            @Override
            public int apiVersion() {
                return version;
            }

            @Override
            public void register(ACPluginContext context) {
                registration.accept(context);
            }
        };
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_PLUGIN_FAIL " + message);
    }
}
