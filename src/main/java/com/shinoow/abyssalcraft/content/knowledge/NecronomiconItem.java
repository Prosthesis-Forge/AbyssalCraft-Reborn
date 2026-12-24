package com.shinoow.abyssalcraft.content.knowledge;

import java.util.List;

import com.shinoow.abyssalcraft.content.knowledge.client.PatchouliNecronomicon;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.item.TooltipCompat;
import com.shinoow.abyssalcraft.core.energy.IEnergyTransporterItem;
import com.shinoow.abyssalcraft.core.energy.EnergyItemInteractions;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * A Necronomicon of one of the five tiers. Used, it opens the guide book of its tier; used on a block while
 * sneaking, it runs a {@link NecronomiconActions Necronomicon action}. It stores Potential Energy, more the higher
 * its tier.
 */
public class NecronomiconItem extends TooltipCompat implements IEnergyTransporterItem {

    /** Faithful PE capacity per book tier (1.12.2 {@code ItemNecronomicon.getMaxEnergy}). */
    private static final int[] MAX_ENERGY = {5000, 10000, 20000, 40000, 100000};

    private final int bookType;

    public NecronomiconItem(int bookType) {
        super(new Properties().stacksTo(1));
        this.bookType = bookType;
    }

    /** The book tier (0 = Necronomicon .. 4 = Abyssalnomicon); gates which entries show (PS-8b). */
    public int bookType() {
        return bookType;
    }

    @Override
    public int getMaxEnergy(ItemStack stack) {
        return bookType >= 0 && bookType < MAX_ENERGY.length ? MAX_ENERGY[bookType] : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            if (Platform.isPhysicalClient()) {
                PatchouliNecronomicon.open(bookType);
            }
        } else if (player instanceof ServerPlayer serverPlayer) {
            com.shinoow.abyssalcraft.content.knowledge.KnowledgeHooks.onBookOpened(serverPlayer, bookType);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player != null && player.isShiftKeyDown()) {
            InteractionResult action = NecronomiconActions.execute(player, level,
                context.getClickedPos(), bookType, context.getHand());
            if (action != InteractionResult.PASS) return action;
        }
        InteractionResult energyInteraction = EnergyItemInteractions.placeInEnergyBlock(context);
        if (energyInteraction != InteractionResult.PASS) {
            return energyInteraction;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.abyssalcraft.book_tier", bookType).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.abyssalcraft.potential_energy",
            (int) getContainedEnergy(stack), getMaxEnergy(stack)).withStyle(ChatFormatting.AQUA));
    }
}
