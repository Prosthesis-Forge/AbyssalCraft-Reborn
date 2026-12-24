package com.shinoow.abyssalcraft.content.ritual.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.creature.misc.DimensionPortal;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.equipment.Rending;
import com.shinoow.abyssalcraft.core.world.DimensionChoice;
import com.shinoow.abyssalcraft.core.world.DimensionData;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;

/** Opens single-use portals to any dimension. In its other mode, it rends like the strongest staff of rending. */
public final class GatekeeperStaffItem extends ItemCompat implements Rending.Tool {

    private static final String MODE = "Mode";

    public GatekeeperStaffItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public Rending rending(ItemStack stack) {
        return ItemDataCompat.getInt(stack, MODE, 0) == 1 ? Rending.OMOTHOL : null;
    }

    /** Switches between portals and attacks, and names the new mode. */
    public Component changeMode(ItemStack stack) {
        ItemDataCompat.putInt(stack, MODE, rending(stack) == null ? 1 : 0);
        return modeName(stack);
    }

    private Component modeName(ItemStack stack) {
        return Component.translatable("tooltip.abyssalcraft.gatekeeper_staff.mode",
            Component.translatable("tooltip.abyssalcraft.gatekeeper_staff." + (rending(stack) == null ? "portal" : "attack")));
    }

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        ItemStack staff = player.getItemInHand(hand);
        Rending rending = rending(staff);
        if (rending != null) return rending.use(level, player, hand);
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide()) changeDestination(staff, level, player);
        return InteractionCompat.success(level);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack staff = context.getItemInHand();
        if (player == null || rending(staff) != null) return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionCompat.success(context.getLevel());
        if (player.isShiftKeyDown()) {
            changeDestination(staff, level, player);
        } else {
            DimensionData destination = DimensionChoice.current(staff, DimensionDataRegistry.instance().others(level.dimension()));
            DimensionPortal.open(MiscEntities.SINGLE_PORTAL.get(), level, context.getClickedPos(), destination.dimension());
            player.displayClientMessage(Component.translatable(destination.displayKey()), true);
        }
        return InteractionCompat.success(level);
    }

    private static void changeDestination(ItemStack staff, Level level, Player player) {
        DimensionData chosen = DimensionChoice.next(staff, DimensionDataRegistry.instance().others(level.dimension()));
        player.displayClientMessage(Component.translatable(chosen.displayKey()), true);
    }

    @Override
    protected void appendTooltip(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(modeName(stack));
        if (rending(stack) != null) {
            Rending.describe(stack, level, tooltip);
        } else {
            DimensionChoice.stored(stack).ifPresent(destination ->
                tooltip.add(Component.translatable(destination.displayKey()).withStyle(ChatFormatting.AQUA)));
        }
    }
}
