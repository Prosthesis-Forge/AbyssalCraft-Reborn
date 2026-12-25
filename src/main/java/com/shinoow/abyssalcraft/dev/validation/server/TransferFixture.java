package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.misc.SpiritItem;
import com.shinoow.abyssalcraft.content.transfer.SpiritAltarBlockEntity;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletStorage;
import com.shinoow.abyssalcraft.content.transfer.TransferContent;
import com.shinoow.abyssalcraft.content.transfer.TransferRoute;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Draws a route between two chests with a Spirit Tablet and lets a Spirit Altar send items along it, through a wall. */
public final class TransferFixture {

    private static final int SEND_INTERVAL = 20;
    private static final int LONGEST_FLIGHT = 100;

    private final ServerLevel level;
    private final ServerPlayer player;
    private final ItemStack tablet = new ItemStack(TransferContent.SPIRIT_TABLET.get());
    private final BlockPos start;
    private final BlockPos end;
    private final BlockPos altar;

    private TransferFixture(ServerLevel level) {
        this.level = level;
        this.player = PlayerDevCompat.player(level);
        this.start = LevelCompat.spawnPoint(level).atY(LevelCompat.top(level) - 12);
        this.end = start.offset(6, 2, 0);
        this.altar = start.south(4);
    }

    public static void run(ServerLevel level) {
        TransferFixture fixture = new TransferFixture(level);
        try {
            fixture.run();
        } finally {
            fixture.cleanUp();
        }
        System.out.println("RR_TRANSFER_OK");
    }

    private void run() {
        player.setItemInHand(InteractionHand.MAIN_HAND, tablet);
        setBlock(start, Blocks.CHEST);
        setBlock(end, Blocks.CHEST);
        setBlock(altar, TransferContent.SPIRIT_ALTAR.get());
        for (int y = 0; y < 4; y++) setBlock(start.offset(3, y, 0), Blocks.STONE);
        chest(start).setItem(0, new ItemStack(Items.COAL));
        chest(start).setItem(1, new ItemStack(Items.SHULKER_BOX));
        chest(start).setItem(2, new ItemStack(Items.DIAMOND, 3));
        NonNullList<ItemStack> filter = NonNullList.withSize(TransferRoute.Filter.SIZE, ItemStack.EMPTY);
        filter.set(0, new ItemStack(Items.DIAMOND));
        filter.set(1, new ItemStack(Items.SHULKER_BOX));
        SpiritTabletStorage.saveFilter(tablet, filter, level.registryAccess());

        use(end);
        require(player.containerMenu == player.inventoryMenu, "the tablet opens the chest");
        require(SpiritTabletStorage.route(tablet).equals(List.of(end)), "the tablet does not record the chest");
        nextMode(SpiritTabletStorage.Mode.APPLY);
        use(start);
        List<TransferRoute> routes = TransferRoute.of(level.getBlockEntity(start));
        require(routes.size() == 1 && routes.get(0).points().equals(List.of(start, end)), "the chest got the routes " + routes);
        require(SpiritTabletStorage.route(tablet).isEmpty(), "the tablet keeps a route that it applied");
        work();
        require(spirits().isEmpty(), "an altar that is switched off sends items");

        use(altar);
        work();
        require(spirits().size() == 1 && count(start, Items.DIAMOND) == 2, "the altar did not send one diamond");
        require(count(end, Items.DIAMOND) == 0, "the diamond did not fly");
        SpiritItem spirit = spirits().get(0);
        int ticks = 0;
        while (!spirit.isRemoved() && ticks++ < LONGEST_FLIGHT) spirit.tick();
        require(spirit.isRemoved() && count(end, Items.DIAMOND) == 1, "the diamond hangs at " + spirit.position());

        for (int slot = 0; slot < chest(end).getContainerSize(); slot++) chest(end).setItem(slot, new ItemStack(Items.STICK, 64));
        work();
        require(spirits().isEmpty() && count(start, Items.DIAMOND) == 2, "the altar sends items to a full chest");
        chest(end).clearContent();
        chest(start).setItem(2, ItemStack.EMPTY);
        work();
        require(spirits().isEmpty(), "the altar sends coal or a shulker box");

        chest(start).setItem(2, new ItemStack(Items.DIAMOND));
        nextMode(SpiritTabletStorage.Mode.CLEAR);
        use(start);
        work();
        require(TransferRoute.of(level.getBlockEntity(start)).isEmpty() && spirits().isEmpty(), "the routes were not cleared");
    }

    private void work() {
        SpiritAltarBlockEntity block = (SpiritAltarBlockEntity) level.getBlockEntity(altar);
        for (int tick = 0; tick < SEND_INTERVAL; tick++) block.serverTick();
    }

    private void use(BlockPos pos) {
        player.gameMode.useItemOn(player, level, tablet, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private void nextMode(SpiritTabletStorage.Mode expected) {
        player.setShiftKeyDown(true);
        player.gameMode.useItem(player, level, tablet, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        require(SpiritTabletStorage.mode(tablet) == expected, "the tablet is in the mode " + SpiritTabletStorage.mode(tablet));
    }

    private List<SpiritItem> spirits() {
        return level.getEntitiesOfClass(SpiritItem.class, new AABB(start).inflate(12.0D));
    }

    private Container chest(BlockPos pos) {
        return (Container) level.getBlockEntity(pos);
    }

    private int count(BlockPos pos, Item item) {
        return chest(pos).countItem(item);
    }

    private void setBlock(BlockPos pos, Block block) {
        level.setBlockAndUpdate(pos, block.defaultBlockState());
    }

    private void cleanUp() {
        player.setShiftKeyDown(false);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        spirits().forEach(SpiritItem::discard);
        for (BlockPos pos : List.of(start, end)) {
            if (level.getBlockEntity(pos) instanceof Container chest) chest.clearContent();
            setBlock(pos, Blocks.AIR);
        }
        setBlock(altar, Blocks.AIR);
        for (int y = 0; y < 4; y++) setBlock(start.offset(3, y, 0), Blocks.AIR);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_TRANSFER_FAIL " + message);
    }
}
