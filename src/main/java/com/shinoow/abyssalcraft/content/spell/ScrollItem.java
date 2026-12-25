package com.shinoow.abyssalcraft.content.spell;

import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.player.MessageCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/** A scroll of some quality with at most one spell written on it. */
public class ScrollItem extends ItemCompat {

    private static final String SPELL_KEY = "Spell";
    private static final int CHARGE_TICKS = 50;

    private final ScrollType type;

    public ScrollItem(ScrollType type) {
        super(ItemCompat.properties().stacksTo(1));
        this.type = type;
    }

    public ScrollType type() {
        return type;
    }

    /** The spell on the scroll, or null. */
    public static Spell spell(ItemStack stack) {
        return Spells.get(ItemDataCompat.getString(stack, SPELL_KEY));
    }

    public static ItemStack inscribe(ItemStack stack, Spell spell) {
        ItemStack result = stack.copyWithCount(1);
        ItemDataCompat.putString(result, SPELL_KEY, spell.id());
        return result;
    }

    @Override
    public int useTicks(ItemStack stack) {
        Spell spell = spell(stack);
        return spell != null && spell.charged() ? CHARGE_TICKS : 0;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return useTicks(stack) > 0 ? UseAnim.BOW : UseAnim.NONE;
    }

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Spell spell = spell(stack);
        if (spell == null) return InteractionResult.FAIL;
        if (spell.charged()) player.startUsingItem(hand);
        else if (player instanceof ServerPlayer caster) cast(caster, spell);
        return InteractionCompat.success(level);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        Spell spell = spell(stack);
        if (spell != null && entity instanceof ServerPlayer caster && cast(caster, spell) && !caster.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }

    private boolean cast(ServerPlayer caster, Spell spell) {
        boolean worked = spell.cast(caster, type);
        if (!worked) MessageCompat.statusLine(caster, Component.translatable("message.abyssalcraft.spell.fizzle"));
        return worked;
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.tiereditem.tier", type.quality()));
        Spell spell = spell(stack);
        if (spell != null) tooltip.add(Component.translatable(spell.translationKey()));
    }
}
