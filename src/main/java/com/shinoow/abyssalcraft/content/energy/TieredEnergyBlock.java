package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.energy.EnergyTier;

import com.shinoow.abyssalcraft.core.machine.EnergyDropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainer;

/** Shared tier metadata for the four five-variant PE network block families. */
public abstract class TieredEnergyBlock extends EnergyDropBlock implements EntityBlock {

    private final EnergyTier tier;

    protected TieredEnergyBlock(BlockBehaviour.Properties properties, EnergyTier tier) {
        super(properties);
        this.tier = tier;
    }

    public final EnergyTier tier() {
        return tier;
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return player.getItemInHand(hand).isEmpty() && level.getBlockEntity(pos) instanceof IEnergyContainer block
            ? EnergyStatus.show(level, player, block) : InteractionResult.PASS;
    }
}
