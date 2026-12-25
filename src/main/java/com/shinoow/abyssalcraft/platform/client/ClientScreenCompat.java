package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

//? if >=26.4 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?} else if >=1.21 {
/*import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}

/** Registers the screens of menus. */
public final class ClientScreenCompat {

    private ClientScreenCompat() {}

    private record Entry<M extends AbstractContainerMenu>(Supplier<MenuType<M>> type, MenuScreens.ScreenConstructor<M, ?> factory) {}

    private static final List<Entry<?>> ENTRIES = new ArrayList<>();

    /** Queue a menu screen for registration. Call (client-side) before {@link #attach}. */
    public static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void queue(
            Supplier<MenuType<M>> type, MenuScreens.ScreenConstructor<M, S> factory) {
        if (ENTRIES.stream().anyMatch(entry -> entry.type().equals(type))) {
            throw new IllegalStateException("Duplicate menu screen supplier queued");
        }
        ENTRIES.add(new Entry<>(type, factory));
    }

    public static void attach(IEventBus modBus) {
        //? if forge {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ClientScreenCompat::registerAll));
        //?} else if >=26.4 {
        /*modBus.addListener((RegisterEvent event) -> event.register(ClientRegistries.MENU_SCREEN, registry ->
            ENTRIES.forEach(entry -> registry.register(BuiltInRegistries.MENU.getKey(entry.type().get()), single(entry.factory())))));
        *///?} else {
        /*modBus.addListener((RegisterMenuScreensEvent event) -> ENTRIES.forEach(entry -> register(event, entry)));
        *///?}
    }

    //? if forge {
    private static void registerAll() {
        ENTRIES.forEach(ClientScreenCompat::register);
    }

    private static <M extends AbstractContainerMenu> void register(Entry<M> entry) {
        MenuScreens.register(entry.type().get(), entry.factory());
    }
    //?}

    //? if >=26.4 {
    /*/^* Another object that does the same: a registry takes no object twice, but several menus share a screen. ^/
    private static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> MenuScreens.ScreenConstructor<M, S> single(
            MenuScreens.ScreenConstructor<M, S> factory) {
        return factory::create;
    }
    *///?}

    //? if neoforge && <26.4 {
    /*private static <M extends AbstractContainerMenu> void register(RegisterMenuScreensEvent event, Entry<M> entry) {
        event.register(entry.type().get(), entry.factory());
    }
    *///?}
}
