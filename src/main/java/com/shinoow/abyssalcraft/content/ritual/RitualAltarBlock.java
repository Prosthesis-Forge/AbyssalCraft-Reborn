package com.shinoow.abyssalcraft.content.ritual;

import com.shinoow.abyssalcraft.content.knowledge.NecronomiconItem;
import com.shinoow.abyssalcraft.core.block.DisplayedItem;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModParticles;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.block.InteractiveBlockCompat;
import com.shinoow.abyssalcraft.platform.player.MessageCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** The centre of a ritual. A right click with a Necronomicon starts the ritual that fits the offerings around it. */
public class RitualAltarBlock extends InteractiveBlockCompat implements EntityBlock {

    public RitualAltarBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AltarStone.PROPERTY, AltarStone.COBBLESTONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AltarStone.PROPERTY);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server
            && level.getBlockEntity(pos) instanceof RitualAltarBlockEntity altar) {
            altar.onBroken(server);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** A fire burns at each corner. It turns blue during a ritual. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ACConfig.particleBlock.get()) return;
        boolean ritual = level.getBlockEntity(pos) instanceof RitualAltarBlockEntity altar && altar.isPerformingRitual();
        for (int corner = 0; corner < 4; corner++) {
            double x = pos.getX() + (corner % 2 == 0 ? 0.25D : 0.75D);
            double z = pos.getZ() + (corner < 2 ? 0.25D : 0.75D);
            level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 1.05D, z, 0.0D, 0.0D, 0.0D);
            level.addParticle(ritual ? ModParticles.BLUE_FLAME.get() : ParticleTypes.FLAME, x, pos.getY() + 1.05D, z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RitualAltarBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide() || type != RitualBlocks.RITUAL_ALTAR_BE.get()) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<RitualAltarBlockEntity>)
            RitualAltarBlockEntity::serverTick;
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!(level.getBlockEntity(pos) instanceof RitualAltarBlockEntity altar)) return InteractionResult.PASS;
        if (player.getItemInHand(hand).getItem() instanceof NecronomiconItem) {
            if (!level.isClientSide()) altar.tryRitual(player, hand);
        } else if (altar.isPerformingRitual()) {
            if (!level.isClientSide()) MessageCompat.statusLine(player, Component.translatable("message.abyssalcraft.ritual.busy"));
        } else {
            return DisplayedItem.exchange(player, hand, altar.getCenterItem(), altar::setCenterItem);
        }
        return InteractionCompat.success(level);
    }
}
