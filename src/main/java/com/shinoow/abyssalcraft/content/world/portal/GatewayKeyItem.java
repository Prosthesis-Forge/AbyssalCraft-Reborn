package com.shinoow.abyssalcraft.content.world.portal;

import com.shinoow.abyssalcraft.content.creature.misc.DimensionPortal;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.core.world.DimensionChoice;
import com.shinoow.abyssalcraft.core.world.DimensionData;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.player.MessageCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Opens portals along the routes of its tier. The silver key also opens and closes portal anchors. */
public final class GatewayKeyItem extends ItemCompat {

    private final int tier;

    public GatewayKeyItem(int tier) {
        super(ItemCompat.properties().stacksTo(1));
        this.tier = tier;
    }

    /** Where the key leads from this level, or null if there is no way. */
    public DimensionData destination(ItemStack key, Level level) {
        DimensionData chosen = DimensionChoice.current(key, choices(level));
        return chosen != null && DimensionDataRegistry.instance().isConnected(level.dimension(), chosen.dimension(), tier)
            ? chosen : null;
    }

    /** What the key can be set to. The silver key offers every dimension, because unchained anchors know no routes. */
    private List<DimensionData> choices(Level level) {
        DimensionDataRegistry registry = DimensionDataRegistry.instance();
        List<DimensionData> reachable = registry.reachableFrom(level.dimension(), tier);
        if (!isSilver()) return reachable;
        List<DimensionData> choices = new ArrayList<>(reachable);
        registry.others(level.dimension()).stream().filter(data -> !reachable.contains(data)).forEach(choices::add);
        return choices;
    }

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide()) changeDestination(player.getItemInHand(hand), level, player);
        return InteractionCompat.success(level);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionCompat.success(context.getLevel());
        ItemStack key = context.getItemInHand();
        if (player.isShiftKeyDown()) {
            changeDestination(key, level, player);
        } else if (isSilver() && level.getBlockEntity(context.getClickedPos()) instanceof PortalAnchorBlockEntity anchor) {
            toggle(anchor, key, level, player);
        } else {
            DimensionData destination = destination(key, level);
            if (destination == null) {
                notify(player, "no_way");
            } else {
                DimensionPortal.open(MiscEntities.PORTAL.get(), level, context.getClickedPos(), destination.dimension());
                MessageCompat.statusLine(player, Component.translatable(destination.displayKey()));
            }
        }
        return InteractionCompat.success(level);
    }

    private boolean isSilver() {
        return tier == DimensionDataRegistry.HIGHEST_TIER;
    }

    private void changeDestination(ItemStack key, Level level, Player player) {
        DimensionData chosen = DimensionChoice.next(key, choices(level));
        if (chosen == null) {
            notify(player, "no_way");
        } else {
            MessageCompat.statusLine(player, Component.translatable(chosen.displayKey()));
        }
    }

    private void toggle(PortalAnchorBlockEntity anchor, ItemStack key, ServerLevel level, Player player) {
        if (anchor.isOpen()) {
            anchor.close();
            notify(player, "deactivated");
            return;
        }
        DimensionData destination = anchor.isUnchained()
            ? DimensionChoice.current(key, choices(level)) : destination(key, level);
        if (destination == null) {
            notify(player, "no_way");
            return;
        }
        anchor.open(destination.dimension());
        notify(player, "activated");
    }

    private static void notify(Player player, String message) {
        MessageCompat.statusLine(player, Component.translatable("message.abyssalcraft.portal." + message));
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.abyssalcraft.gateway_key.tier", tier).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.abyssalcraft.gateway_key.cycle").withStyle(ChatFormatting.GRAY));
        if (isSilver()) {
            tooltip.add(Component.translatable("tooltip.abyssalcraft.gateway_key.anchor").withStyle(ChatFormatting.GRAY));
        }
        DimensionChoice.stored(stack).ifPresent(destination ->
            tooltip.add(Component.translatable("tooltip.abyssalcraft.gateway_key.destination",
                Component.translatable(destination.displayKey())).withStyle(ChatFormatting.AQUA)));
    }
}
