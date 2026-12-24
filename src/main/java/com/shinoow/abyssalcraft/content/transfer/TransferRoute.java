package com.shinoow.abyssalcraft.content.transfer;

import java.util.Arrays;
import java.util.List;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.BlockDataCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A way for items from one inventory to another. It is kept with the inventory where it starts.
 *
 * @param points the inventories at both ends and the places between them
 * @param exit   the side on which items leave the first inventory
 * @param entry  the side on which they enter the last one
 */
public record TransferRoute(List<BlockPos> points, Direction exit, Direction entry, Filter filter) {

    private static final String KEY = "abyssalcraft:transfer";
    private static final String ROUTES = "Routes";

    public TransferRoute {
        points = List.copyOf(points);
    }

    public BlockPos start() {
        return points.get(0);
    }

    public BlockPos end() {
        return points.get(points.size() - 1);
    }

    /** The routes that start at an inventory. */
    public static List<TransferRoute> of(BlockEntity inventory) {
        return BlockDataCompat.read(inventory, KEY).list(ROUTES).stream().map(TransferRoute::load).toList();
    }

    public void addTo(BlockEntity inventory) {
        List<TransferRoute> routes = of(inventory);
        BlockDataCompat.write(inventory, KEY, data -> {
            DataWriter.ListWriter list = data.list(ROUTES);
            routes.forEach(route -> route.save(list.add()));
            save(list.add());
        });
    }

    public static void clear(BlockEntity inventory) {
        BlockDataCompat.remove(inventory, KEY);
    }

    public void save(DataWriter out) {
        out.putLongs("Points", points.stream().mapToLong(BlockPos::asLong).toArray());
        out.putEnum("Exit", exit);
        out.putEnum("Entry", entry);
        filter.save(out);
    }

    public static TransferRoute load(DataReader in) {
        return new TransferRoute(Arrays.stream(in.getLongs("Points")).mapToObj(BlockPos::of).toList(),
            in.getEnum("Exit", Direction.class, Direction.UP), in.getEnum("Entry", Direction.class, Direction.DOWN), Filter.load(in));
    }

    /** Which items may pass. Without any items in it, all of them may. */
    public record Filter(NonNullList<ItemStack> items, boolean ignoreSubtypes, boolean matchComponents) {

        public static final int SIZE = 5;

        public boolean lets(ItemStack stack) {
            return items.stream().allMatch(ItemStack::isEmpty) || items.stream().anyMatch(item -> matches(item, stack));
        }

        private boolean matches(ItemStack item, ItemStack stack) {
            if (item.isEmpty() || !ItemStack.isSameItem(item, stack)) return false;
            if (matchComponents) {
                return ignoreSubtypes ? ItemDataCompat.isSameIgnoringDamage(item, stack) : ItemDataCompat.isSame(item, stack);
            }
            return ignoreSubtypes || item.getDamageValue() == stack.getDamageValue();
        }

        void save(DataWriter out) {
            out.child("Filter").putItems(items);
            out.putBoolean("IgnoreSubtypes", ignoreSubtypes);
            out.putBoolean("MatchComponents", matchComponents);
        }

        static Filter load(DataReader in) {
            NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
            in.child("Filter").getItems(items);
            return new Filter(items, in.getBoolean("IgnoreSubtypes"), in.getBoolean("MatchComponents"));
        }
    }
}
