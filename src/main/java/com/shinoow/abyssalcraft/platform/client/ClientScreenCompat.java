package com.shinoow.abyssalcraft.platform.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}

/** Registers the screens of menus and draws the background behind a screen. */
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

    /** Attach the client-setup listener to the MOD bus (client side only). */
    public static void attach(IEventBus modBus) {
        //? if forge {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ClientScreenCompat::registerAll));
        //?} else {
        /*modBus.addListener((RegisterMenuScreensEvent event) -> registerAll(event));
        *///?}
    }

    //? if forge {
    private static void registerAll() {
        for (Entry<?> entry : ENTRIES) {
            registerOne(entry);
        }
    }

    private static <M extends AbstractContainerMenu> void registerOne(Entry<M> entry) {
        MenuScreens.register(entry.type().get(), entry.factory());
    }
    //?} else {
    /*private static void registerAll(RegisterMenuScreensEvent event) {
        for (Entry<?> entry : ENTRIES) {
            registerOne(event, entry);
        }
    }

    private static <M extends AbstractContainerMenu> void registerOne(RegisterMenuScreensEvent event, Entry<M> entry) {
        event.register(entry.type().get(), entry.factory());
    }
    *///?}

    /** Draw the standard screen background, absorbing the 1.21 {@code renderBackground} signature change. */
    public static void background(Screen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if >=1.21 {
        /*screen.renderBackground(graphics, mouseX, mouseY, partialTick);
        *///?} else {
        screen.renderBackground(graphics);
        //?}
    }
}
