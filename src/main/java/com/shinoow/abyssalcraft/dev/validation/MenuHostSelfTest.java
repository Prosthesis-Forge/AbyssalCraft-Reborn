package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTableMenu;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTables;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletMenu;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletStorage;
import com.shinoow.abyssalcraft.content.transfer.TransferContent;
import com.shinoow.abyssalcraft.content.transfer.TransferRoute;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.platform.item.InventoryCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class MenuHostSelfTest {

    private MenuHostSelfTest() {}

    public static void run(HolderLookup.Provider registries) {
        testResearchLayout();
        testTabletStorage(registries);
        testTransferRoundTrip(registries);
        System.out.println("RR_MENU_HOST_SELF_TEST_OK");
    }

    private static void testResearchLayout() {
        ResearchTableMenu menu = new ResearchTableMenu(ResearchTables.RESEARCH_TABLE_MENU.get(), 1,
            InventoryCompat.empty());
        require(menu.slots.size() == 36, "research table must expose only the player inventory");
        require(menu.slots.get(0).x == 8 && menu.slots.get(0).y == 156,
            "research table inventory did not move down by 72 pixels");
        require(menu.slots.get(35).x == 152 && menu.slots.get(35).y == 214,
            "research table hotbar layout is not the 238-high layout");
    }

    private static void testTabletStorage(HolderLookup.Provider registries) {
        ItemStack tablet = new ItemStack(TransferContent.SPIRIT_TABLET.get());
        SpiritTabletStorage.nextMode(tablet);
        SpiritTabletStorage.nextMode(tablet);
        ResourceLocation dimension = ACRef.parse("minecraft:overworld");
        SpiritTabletStorage.appendRoute(tablet, new BlockPos(3, 4, 5), Direction.WEST, dimension);
        SpiritTabletStorage.appendRoute(tablet, new BlockPos(8, 9, 10), Direction.DOWN, dimension);
        NonNullList<ItemStack> filter = NonNullList.withSize(TransferRoute.Filter.SIZE, ItemStack.EMPTY);
        filter.set(0, new ItemStack(Items.DIAMOND));
        SpiritTabletStorage.saveFilter(tablet, filter, registries);
        require(SpiritTabletStorage.mode(tablet) == SpiritTabletStorage.Mode.CLEAR
            && SpiritTabletStorage.route(tablet).equals(List.of(new BlockPos(3, 4, 5), new BlockPos(8, 9, 10)))
            && SpiritTabletStorage.entrySide(tablet) == Direction.DOWN
            && SpiritTabletStorage.isRouteDimension(tablet, dimension)
            && SpiritTabletStorage.loadFilter(tablet, registries).get(0).is(Items.DIAMOND),
            "spirit tablet data did not round-trip");
        SpiritTabletStorage.toggleIgnoreSubtypes(tablet);
        SpiritTabletStorage.toggleMatchComponents(tablet);
        require(SpiritTabletStorage.ignoreSubtypes(tablet) && SpiritTabletStorage.matchComponents(tablet),
            "spirit tablet filter toggles did not persist");

        Inventory offhandInventory = InventoryCompat.empty();
        SpiritTabletMenu offhandMenu = new SpiritTabletMenu(3, offhandInventory,
            new SimpleContainer(TransferRoute.Filter.SIZE), InteractionHand.OFF_HAND, tablet);
        require(offhandMenu.slots.size() == 41 && offhandMenu.ignoreSubtypes()
            && offhandMenu.matchComponents(),
            "offhand spirit tablet menu did not bind the persisted filter flags");
    }

    private static void testTransferRoundTrip(HolderLookup.Provider registries) {
        TransferRoute route = new TransferRoute(List.of(new BlockPos(1, 2, 3), new BlockPos(4, 5, 6), new BlockPos(7, 8, 9)),
            Direction.EAST, Direction.DOWN, filter(new ItemStack(Items.DIAMOND), true, false));
        TransferRoute restored = TransferRoute.load(DataCompat.written(registries, route::save));
        require(restored.points().equals(route.points()) && restored.exit() == Direction.EAST && restored.entry() == Direction.DOWN
            && restored.filter().ignoreSubtypes() && !restored.filter().matchComponents()
            && restored.filter().lets(new ItemStack(Items.DIAMOND)) && !restored.filter().lets(new ItemStack(Items.COAL)),
            "a transfer route did not round-trip");

        ItemStack worn = new ItemStack(Items.DIAMOND_PICKAXE);
        worn.setDamageValue(20);
        require(filter(new ItemStack(Items.DIAMOND_PICKAXE), true, true).lets(worn), "a filter that ignores damage stops a worn tool");
        require(!filter(new ItemStack(Items.DIAMOND_PICKAXE), false, false).lets(worn), "a filter lets a worn tool through");
        require(filter(ItemStack.EMPTY, false, true).lets(worn), "an empty filter stops items");
    }

    private static TransferRoute.Filter filter(ItemStack item, boolean ignoreSubtypes, boolean matchComponents) {
        NonNullList<ItemStack> items = NonNullList.withSize(TransferRoute.Filter.SIZE, ItemStack.EMPTY);
        items.set(0, item);
        return new TransferRoute.Filter(items, ignoreSubtypes, matchComponents);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
