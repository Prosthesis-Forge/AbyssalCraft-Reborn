package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.IEnergyManipulator;
import com.shinoow.abyssalcraft.core.energy.ManipulatorState;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** A ritual charm, which amplifies a statue or takes its amplifier away. */
public final class AmplifierCharmItem extends ItemCompat {

    private final AmplifierType amplifier;
    private final DeityType deity;

    public AmplifierCharmItem(AmplifierType amplifier, DeityType deity) {
        super(new Item.Properties());
        this.amplifier = amplifier;
        this.deity = deity;
    }

    public AmplifierType amplifier() {
        return amplifier;
    }

    public DeityType deity() {
        return deity;
    }

    @Override
    public String getDescriptionId() {
        return "item.abyssalcraft." + familyId();
    }

    private String familyId() {
        if (deity == null) {
            return "charm";
        }
        return switch (deity) {
            case CTHULHU -> "cthulhucharm";
            case HASTUR -> "hasturcharm";
            case JZAHAR -> "jzaharcharm";
            case AZATHOTH -> "azathothcharm";
            case NYARLATHOTEP -> "nyarlathotepcharm";
            case SHUBNIGGURATH -> "shubniggurathcharm";
            case YOGSOTHOTH -> "yogsothothcharm";
        };
    }

    /** Puts this charm to work on a statue, or stops the one at work if this one improves nothing. */
    private boolean applyTo(ManipulatorState statue) {
        return amplifier == null ? statue.deactivate() : statue.activate(amplifier, deity);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof IEnergyManipulator manipulator)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && applyTo(manipulator.manipulator())) {
            if (amplifier != null && context.getPlayer() != null
                && !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, context.getClickedPos(), SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS, 0.2F, 1.0F);
        }
        return InteractionCompat.success(level);
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.abyssalcraft.charm.amplifier",
            amplifier == null ? Component.translatable("tooltip.abyssalcraft.charm.none")
                : Component.translatable("tooltip.abyssalcraft.charm." + amplifier.name().toLowerCase()))
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.abyssalcraft.charm.deity",
            deity == null ? Component.translatable("tooltip.abyssalcraft.charm.none") : deity.displayName())
            .withStyle(ChatFormatting.GRAY));
    }
}
