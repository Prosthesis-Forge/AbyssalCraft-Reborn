package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.equipment.SwordCompat;
import com.shinoow.abyssalcraft.platform.equipment.ToolCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Sacthoth's blade, growing stronger as it harvests up to one thousand souls. */
public final class SoulReaperItem extends SwordCompat {

    private static final String SOULS = "souls";
    private static final int MAX_SOULS = 1000;

    public SoulReaperItem() {
        super(ToolCompat.weaponTier(2000, 26.0F, 0, ToolItems.repair("shadow_gem")),
            3, -2.4F, ItemCompat.properties());
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    protected void whileHeld(ItemStack stack, LivingEntity holder) {
        applySoulEffects(holder, souls(stack));
    }

    @Override
    protected void afterHit(ItemStack stack, LivingEntity target) {
        int souls = souls(stack);
        if (!target.isAlive() && souls < MAX_SOULS) ItemDataCompat.putInt(stack, SOULS, souls + 1);
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.abyssalcraft.soulreaper", souls(stack), MAX_SOULS));
    }

    public static int souls(ItemStack stack) {
        return Math.min(MAX_SOULS, Math.max(0, ItemDataCompat.getInt(stack, SOULS, 0)));
    }

    private static void applySoulEffects(LivingEntity holder, int souls) {
        if (souls < 60) return;

        int strength = souls >= 500 ? 2 : souls >= 125 ? 1 : 0;
        holder.addEffect(MobEffectCompat.vanillaEffect(MobEffects.DAMAGE_BOOST, 20, strength));
        if (souls >= 125) {
            int speed = souls >= 1000 ? 2 : souls >= 500 ? 1 : 0;
            holder.addEffect(MobEffectCompat.vanillaEffect(MobEffects.MOVEMENT_SPEED, 20, speed));
        }
        if (souls >= 250) {
            holder.addEffect(MobEffectCompat.vanillaEffect(MobEffects.DAMAGE_RESISTANCE, 20, 0));
        }
        if (souls >= 500) {
            holder.addEffect(MobEffectCompat.vanillaEffect(MobEffects.FIRE_RESISTANCE, 20, 0));
        }
        if (souls >= 1000) {
            holder.addEffect(MobEffectCompat.vanillaEffect(MobEffects.SATURATION, 20, 0));
            if (!holder.hasEffect(MobEffects.HEALTH_BOOST)) {
                holder.addEffect(MobEffectCompat.vanillaEffect(MobEffects.HEALTH_BOOST, 1200, 2));
            }
        }
    }
}
