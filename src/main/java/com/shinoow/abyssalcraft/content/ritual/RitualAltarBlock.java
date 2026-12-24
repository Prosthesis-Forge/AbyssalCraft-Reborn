package com.shinoow.abyssalcraft.content.ritual;

import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.content.knowledge.NecronomiconItem;
import com.shinoow.abyssalcraft.platform.block.InteractiveBlockCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
            altar.onBroken(server, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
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
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof RitualAltarBlockEntity altar) {
            if (altar.isPerformingRitual()) {
                player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.busy"), true);
            } else if (!altar.getCenterItem().isEmpty()) {
                ItemStack returned = altar.takeCenterItem();
                if (!player.addItem(returned)) {
                    player.drop(returned, false);
                }
            }
        }
        return InteractionCompat.success(level);
    }

    @Override
    protected InteractionResult onUseAcceptedItem(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                  Player player, InteractionHand hand) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof RitualAltarBlockEntity altar) {
            if (stack.getItem() instanceof NecronomiconItem) {
                altar.tryRitual(level, pos, player, hand);
            } else if (altar.isPerformingRitual()) {
                player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.busy"), true);
            } else if (altar.getCenterItem().isEmpty()) {
                altar.setCenterItem(stack);
                if (!player.getAbilities().instabuild) stack.shrink(1);
            } else {
                ItemStack returned = altar.takeCenterItem();
                if (!player.addItem(returned)) player.drop(returned, false);
            }
        }
        return InteractionCompat.success(level);
    }

    @Override
    protected boolean acceptsHeldItem() {
        return true;
    }
}
