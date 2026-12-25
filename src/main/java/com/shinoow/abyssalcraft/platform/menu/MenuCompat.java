package com.shinoow.abyssalcraft.platform.menu;

import com.shinoow.abyssalcraft.platform.InteractionCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

//? if forge {
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.network.NetworkHooks;
//?} else {
/*import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
*///?}

//? if >=26.4 {
/*import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
*///?}

/**
 * Compat: MenuType creation + server-side opening with a client-synced buffer (loader axis).
 *
 * <p>Forge uses {@code IForgeMenuType.create} / {@code NetworkHooks.openScreen}, NeoForge
 * {@code IMenuTypeExtension.create} / {@code Player.openMenu(provider, buffer)}; both take the same
 * {@code (windowId, inventory, buffer)} factory.
 */
public final class MenuCompat {

    private MenuCompat() {}

    /** Client-side menu factory receiving the extra data the server wrote when opening. */
    @FunctionalInterface
    public interface Factory<T extends AbstractContainerMenu> {
        T create(int windowId, Inventory inventory, FriendlyByteBuf data);
    }

    public static <T extends AbstractContainerMenu> MenuType<T> create(Factory<T> factory) {
        //? if forge {
        return IForgeMenuType.create((windowId, inventory, data) -> factory.create(windowId, inventory, data));
        //?} else {
        /*return IMenuTypeExtension.create((windowId, inventory, data) -> factory.create(windowId, inventory, data));
        *///?}
    }

    /** Opens the menu of the block entity at a place for a player who clicked on it, on both sides. */
    public static InteractionResult openAt(Level level, BlockPos pos, Player player) {
        if (player instanceof ServerPlayer user && level.getBlockEntity(pos) instanceof MenuProvider provider) open(user, provider, pos);
        return InteractionCompat.success(level);
    }

    /**
     * Open a container menu server-side, writing the block position into the sync buffer for the
     * client factory (block-backed menus such as the machines).
     */
    public static void open(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        open(player, provider, buffer -> buffer.writeBlockPos(pos));
    }

    /**
     * Open a container menu server-side with an arbitrary sync-buffer writer, so item-backed containers
     * (crystal bag / spirit tablet / spellbook) can send their size / owner instead of a block pos.
     * Forge routes through {@code NetworkHooks.openScreen}; NeoForge through the
     * {@code Player.openMenu(MenuProvider, Consumer)} extension (its buffer is a {@code
     * RegistryFriendlyByteBuf}, a {@code FriendlyByteBuf} subtype, so the writer adapts by method ref).
     */
    public static void open(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraData) {
        //? if forge {
        NetworkHooks.openScreen(player, provider, extraData);
        //?} else if >=26.4 {
        /*player.openMenu(new WithExtraData(provider, extraData));
        *///?} else {
        /*player.openMenu(provider, extraData::accept);
        *///?}
    }

    //? if >=26.4 {
    /*/^* From 26.4 on the provider itself writes the data for the client. ^/
    private record WithExtraData(MenuProvider provider, Consumer<FriendlyByteBuf> extraData) implements MenuProvider {

        @Override
        public Component getDisplayName() {
            return provider.getDisplayName();
        }

        @Override
        public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
            return provider.createMenu(windowId, inventory, player);
        }

        @Override
        public boolean shouldTriggerClientSideContainerClosingOnOpen() {
            return provider.shouldTriggerClientSideContainerClosingOnOpen();
        }

        @Override
        public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
            extraData.accept(buffer);
        }
    }
    *///?}
}
