package com.shinoow.abyssalcraft.content.ritual.item;

import java.util.List;

import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.core.energy.PotentialEnergyItem;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.content.ritual.network.InterdimensionalCageMessage;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.core.spell.SpellUtils;

import net.minecraft.world.InteractionResult;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** A cage that holds one living creature, except a boss, for energy that depends on its size. */
public final class InterdimensionalCageItem extends PotentialEnergyItem {

    private static final String CREATURE = "Entity";
    private static final String CREATURE_NAME = "EntityName";

    public InterdimensionalCageItem() {
        super(1000);
    }

    public static boolean hasCreature(ItemStack stack) {
        return ItemDataCompat.read(stack).has(CREATURE);
    }

    /** Puts the creature into the cage and out of the world. */
    public static void capture(ItemStack stack, LivingEntity target) {
        ItemDataCompat.update(stack, data -> {
            data.put(CREATURE, CompoundTag.CODEC, EntityDataCompat.save(target));
            data.putString(CREATURE_NAME, target.getName().getString());
        });
        target.discard();
    }

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hasCreature(stack)) {
            if (level instanceof ServerLevel server) release(server, player, stack);
        } else if (level.isClientSide()) {
            LivingEntity target = SpellUtils.rayTraceTarget(player, 3.0F);
            if (target != null) ACNetwork.sendToServer(new InterdimensionalCageMessage(target.getId(), hand));
        }
        return InteractionCompat.success(level);
    }

    private static void release(ServerLevel level, Player player, ItemStack stack) {
        HitResult hit = player.pick(5.0D, 0.0F, true);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
        if (!player.mayUseItemAt(pos, blockHit.getDirection(), stack)) return;
        Entity entity = ItemDataCompat.read(stack).get(CREATURE, CompoundTag.CODEC)
            .map(creature -> EntityDataCompat.create(creature, level)).orElse(null);
        if (entity == null) return;
        entity.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
            level.random.nextFloat() * 360.0F, 0.0F);
        if (level.addFreshEntity(entity)) ItemDataCompat.remove(stack, CREATURE, CREATURE_NAME);
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        String name = ItemDataCompat.getString(stack, CREATURE_NAME);
        if (!name.isEmpty()) tooltip.add(Component.literal(name).withStyle(ChatFormatting.GOLD));
        super.appendTooltip(stack, tooltip, flag);
    }

    public static float energyCost(LivingEntity target) {
        return energyCost(target.getBbWidth(), target.getBbHeight());
    }

    public static float energyCost(float width, float height) {
        return height * width * width * 100.0F;
    }
}