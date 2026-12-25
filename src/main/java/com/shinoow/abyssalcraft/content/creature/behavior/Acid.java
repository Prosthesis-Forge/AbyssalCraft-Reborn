package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** What the acid of the shoggoths does to creatures, to their armor and to blocks. */
public final class Acid {

    /** The armor and the blocks that acid cannot harm. */
    public static final String PROOF = "acid_proof";
    private static final TagKey<Item> PROOF_ARMOR = TagKey.create(Registries.ITEM, ACRef.id(PROOF));
    private static final TagKey<Block> PROOF_BLOCKS = TagKey.create(Registries.BLOCK, ACRef.id(PROOF));
    private static final EquipmentSlot[] ARMOR =
        {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Acid() {}

    /** Burns a creature and wears its armor off. A raised shield takes the acid in its place, if the config allows it. */
    public static void burn(LivingEntity victim, DamageSource acid, float damage, int corrosion) {
        if (damage <= 0.0F) return;
        if (DamageCompat.isBlocked(victim, acid)) {
            if (ACConfig.shieldsBlockAcid.get()) {
                DurabilityCompat.damageHeld(victim.getUseItem(), corrosion * 3 / 2, victim, victim.getUsedItemHand());
                return;
            }
            victim.stopUsingItem();
        }
        if (!DamageCompat.hurt(victim, acid, damage)) return;
        for (EquipmentSlot slot : ARMOR) {
            ItemStack armor = victim.getItemBySlot(slot);
            if (!armor.is(PROOF_ARMOR)) DurabilityCompat.damage(armor, corrosion, victim, slot);
        }
    }

    /** Dissolves a block that is soft enough. */
    public static void melt(Level level, BlockPos pos, Entity culprit) {
        if (!(level instanceof ServerLevel server) || ACConfig.no_acid_breaking_blocks.get() || !LevelCompat.canMobsGrief(server)) return;
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.liquid() || state.hasBlockEntity() || state.is(PROOF_BLOCKS)) return;
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness >= 0.0F && hardness < ACConfig.acidResistanceHardness.get()) level.destroyBlock(pos, false, culprit);
    }
}
