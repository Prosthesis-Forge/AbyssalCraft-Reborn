package com.shinoow.abyssalcraft.content.transfer;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The mode, the route being drawn and the filter on a Spirit Tablet. */
public final class SpiritTabletStorage {

    public enum Mode { RECORD, APPLY, CLEAR }

    private static final String MODE = "Mode";
    private static final String ROUTE = "Route";
    private static final String ROUTE_DIMENSION = "RouteDimension";
    private static final String ENTRY_SIDE = "EntrySide";
    private static final String FILTER = "FilterItems";
    private static final String IGNORE_SUBTYPES = "FilterSubtypes";
    private static final String MATCH_COMPONENTS = "FilterNBT";

    private SpiritTabletStorage() {}

    public static Mode mode(ItemStack tablet) {
        return Mode.values()[Math.floorMod(ItemDataCompat.getInt(tablet, MODE, 0), Mode.values().length)];
    }

    public static Component modeName(ItemStack tablet) {
        return Component.translatable("gui.abyssalcraft.spirit_tablet.mode." + mode(tablet).name().toLowerCase(Locale.ROOT));
    }

    public static void nextMode(ItemStack tablet) {
        ItemDataCompat.putInt(tablet, MODE, mode(tablet).ordinal() + 1);
    }

    public static List<BlockPos> route(ItemStack tablet) {
        return Arrays.stream(ItemDataCompat.read(tablet).getLongs(ROUTE)).mapToObj(BlockPos::of).toList();
    }

    /** Adds a point to the route, or starts a new one in another dimension. */
    public static void appendRoute(ItemStack tablet, BlockPos position, Direction entrySide,
                                   ResourceLocation dimension) {
        long[] previous = isRouteDimension(tablet, dimension)
            ? ItemDataCompat.read(tablet).getLongs(ROUTE) : new long[0];
        long[] route = Arrays.copyOf(previous, previous.length + 1);
        route[previous.length] = position.asLong();
        ItemDataCompat.update(tablet, data -> {
            data.putLongs(ROUTE, route);
            data.putInt(ENTRY_SIDE, entrySide.get3DDataValue());
            data.putString(ROUTE_DIMENSION, dimension.toString());
        });
    }

    public static void clearRoute(ItemStack tablet) {
        ItemDataCompat.remove(tablet, ROUTE, ENTRY_SIDE, ROUTE_DIMENSION);
    }

    public static Direction entrySide(ItemStack tablet) {
        return Direction.from3DDataValue(ItemDataCompat.getInt(tablet, ENTRY_SIDE, 0));
    }

    public static boolean isRouteDimension(ItemStack tablet, ResourceLocation dimension) {
        return routeDimension(tablet).equals(dimension.toString());
    }

    /** The dimension of the route, or an empty text without a route. */
    public static String routeDimension(ItemStack tablet) {
        return ItemDataCompat.getString(tablet, ROUTE_DIMENSION);
    }

    public static boolean ignoreSubtypes(ItemStack tablet) {
        return ItemDataCompat.read(tablet).getBoolean(IGNORE_SUBTYPES);
    }

    public static boolean matchComponents(ItemStack tablet) {
        return ItemDataCompat.read(tablet).getBoolean(MATCH_COMPONENTS);
    }

    public static void toggleIgnoreSubtypes(ItemStack tablet) {
        toggle(tablet, IGNORE_SUBTYPES);
    }

    public static void toggleMatchComponents(ItemStack tablet) {
        toggle(tablet, MATCH_COMPONENTS);
    }

    private static void toggle(ItemStack tablet, String key) {
        boolean value = !ItemDataCompat.read(tablet).getBoolean(key);
        ItemDataCompat.update(tablet, data -> data.putBoolean(key, value));
    }

    public static NonNullList<ItemStack> loadFilter(ItemStack tablet, HolderLookup.Provider registries) {
        NonNullList<ItemStack> filter = NonNullList.withSize(TransferRoute.Filter.SIZE, ItemStack.EMPTY);
        ItemDataCompat.read(tablet, registries).child(FILTER).getItems(filter);
        return filter;
    }

    public static TransferRoute.Filter filter(ItemStack tablet, HolderLookup.Provider registries) {
        return new TransferRoute.Filter(loadFilter(tablet, registries), ignoreSubtypes(tablet), matchComponents(tablet));
    }

    public static int filterCount(ItemStack tablet) {
        return ItemDataCompat.read(tablet).child(FILTER).itemCount();
    }

    public static void saveFilter(ItemStack tablet, NonNullList<ItemStack> filter,
                                  HolderLookup.Provider registries) {
        ItemDataCompat.update(tablet, registries, data -> data.child(FILTER).putItems(filter));
    }
}
