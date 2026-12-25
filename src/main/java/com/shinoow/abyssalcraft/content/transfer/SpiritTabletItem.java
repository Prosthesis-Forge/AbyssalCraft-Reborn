package com.shinoow.abyssalcraft.content.transfer;

import com.shinoow.abyssalcraft.core.item.PortableContainerItem;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.CapabilityAccess;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import com.shinoow.abyssalcraft.platform.player.MessageCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

public final class SpiritTabletItem extends ItemCompat implements PortableContainerItem {

    public SpiritTabletItem() {
        super(ItemCompat.properties().stacksTo(1));
    }

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer user) {
            ItemStack tablet = player.getItemInHand(hand);
            if (player.isShiftKeyDown()) SpiritTabletStorage.nextMode(tablet);
            else openMenu(user, hand, tablet);
        }
        return InteractionCompat.success(level);
    }

    public static void openMenu(ServerPlayer player, InteractionHand hand, ItemStack tablet) {
        MenuCompat.open(player, new SimpleMenuProvider((windowId, inventory, ignored) -> new SpiritTabletMenu(windowId, inventory,
            new SpiritTabletInventory(player, hand, tablet), hand, tablet),
            Component.translatable("container.abyssalcraft.spirit_tablet")),
            buffer -> buffer.writeBoolean(hand == InteractionHand.MAIN_HAND));
    }

    @Override
    protected InteractionResult onUseFirst(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) return InteractionResult.PASS;
        BlockPos beside = context.getClickedPos().relative(context.getClickedFace());
        if (player instanceof ServerPlayer user && user.mayUseItemAt(beside, context.getClickedFace(), context.getItemInHand())) {
            useOnBlock(user, context);
        }
        return InteractionCompat.success(context.getLevel());
    }

    private static void useOnBlock(ServerPlayer player, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack tablet = context.getItemInHand();
        BlockEntity block = level.getBlockEntity(pos);
        boolean isInventory = CapabilityAccess.itemView(level, pos, context.getClickedFace()) != null;
        SpiritTabletStorage.Mode mode = SpiritTabletStorage.mode(tablet);
        if (block instanceof SpiritAltarBlockEntity altar) {
            altar.useTablet(player, mode);
        } else if (mode == SpiritTabletStorage.Mode.RECORD) {
            SpiritTabletStorage.appendRoute(tablet, isInventory ? pos : pos.above(), context.getClickedFace(),
                ACRef.of(level.dimension()));
            tell(player, isInventory ? "path_added" : "waypoint_added");
        } else if (block == null || !isInventory) {
            tell(player, "no_inventory");
        } else if (mode == SpiritTabletStorage.Mode.APPLY) {
            tell(player, applyRoute(tablet, block, context.getClickedFace()));
        } else {
            TransferRoute.clear(block);
            SpiritAltarBlockEntity.routesChanged(level, pos);
            tell(player, "cleared");
        }
    }

    /** Lets the route on the tablet start at an inventory, and returns what to tell the player. */
    private static String applyRoute(ItemStack tablet, BlockEntity inventory, Direction exit) {
        Level level = inventory.getLevel();
        List<BlockPos> points = new ArrayList<>(SpiritTabletStorage.route(tablet));
        if (points.isEmpty() || !SpiritTabletStorage.isRouteDimension(tablet, ACRef.of(level.dimension()))) return "bad_route";
        BlockPos end = points.get(points.size() - 1);
        if (end.equals(inventory.getBlockPos()) || !level.isLoaded(end)
            || CapabilityAccess.itemView(level, end, SpiritTabletStorage.entrySide(tablet)) == null) {
            return "no_destination";
        }
        points.add(0, inventory.getBlockPos());
        new TransferRoute(points, exit, SpiritTabletStorage.entrySide(tablet), SpiritTabletStorage.filter(tablet, level.registryAccess()))
            .addTo(inventory);
        SpiritTabletStorage.clearRoute(tablet);
        SpiritAltarBlockEntity.routesChanged(level, inventory.getBlockPos());
        return "applied";
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.abyssalcraft.spirit_tablet.mode",
            SpiritTabletStorage.modeName(stack)).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.abyssalcraft.spirit_tablet.route",
            SpiritTabletStorage.route(stack).size()).withStyle(ChatFormatting.GRAY));
    }

    private static void tell(Player player, String key) {
        MessageCompat.statusLine(player, Component.translatable("message.abyssalcraft.spirit_tablet." + key));
    }
}
