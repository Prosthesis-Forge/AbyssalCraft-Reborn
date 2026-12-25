package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.core.energy.PotentialEnergyItem;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A staff that does nothing but rend. */
public final class StaffOfRendingItem extends PotentialEnergyItem implements Rending.Tool {

    private final Rending rending;

    public StaffOfRendingItem(Rending rending) {
        super(100 * (rending.ordinal() + 1), ItemCompat.enchantable(5 * (rending.ordinal() + 1)));
        this.rending = rending;
    }

    @Override
    public Rending rending(ItemStack stack) {
        return rending;
    }

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        return rending.use(level, player, hand);
    }

    @Override
    protected void appendTooltip(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.abyssalcraft.tier", rending.ordinal()));
        Rending.describe(stack, level, tooltip);
        super.appendTooltip(stack, tooltip, flag);
    }
}
