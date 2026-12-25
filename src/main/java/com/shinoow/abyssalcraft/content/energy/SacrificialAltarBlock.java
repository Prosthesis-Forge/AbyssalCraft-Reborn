package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.block.BlockParticles;
import com.shinoow.abyssalcraft.core.block.DisplayedItem;
import com.shinoow.abyssalcraft.core.energy.EnergyTier;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.machine.TickingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Collects the life force of creatures that die nearby, in five tiers. */
public final class SacrificialAltarBlock extends TieredEnergyBlock implements TickingBlock {

    private static final VoxelShape SHAPE = box(2.4D, 0.0D, 2.4D, 13.6D, 14.4D, 13.6D);

    public SacrificialAltarBlock(BlockBehaviour.Properties properties, EnergyTier tier) {
        super(properties, tier);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SacrificialAltarBlockEntity(pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0 && level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar && altar.isResting()) {
            BlockParticles.show(level, pos, 1.0D, ParticleTypes.LAVA);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() || !(level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar)) {
            return InteractionResult.PASS;
        }
        if (altar.getStoredItem().isEmpty() && !(player.getItemInHand(hand).getItem() instanceof IEnergyContainerItem)) {
            return EnergyStatus.show(level, player, altar);
        }
        return DisplayedItem.exchange(player, hand, altar.getStoredItem(), altar::setStoredItem);
    }
}
