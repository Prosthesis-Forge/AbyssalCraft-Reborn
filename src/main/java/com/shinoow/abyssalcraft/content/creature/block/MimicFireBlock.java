package com.shinoow.abyssalcraft.content.creature.block;

import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.block.FireBlockCompat;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.content.creature.network.FireMessage;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Faster-spreading legacy demon fire, kept distinct so players can extinguish it remotely. */
public final class MimicFireBlock extends FireBlockCompat {

    public MimicFireBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            ACNetwork.sendToServer(new FireMessage(pos));
            player.swing(hand);
        }
        return InteractionCompat.success(level);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos) || level.isRainingAt(pos)) {
            level.removeBlock(pos, false);
            return;
        }
        if (random.nextFloat() < 0.2F) {
            super.tick(state, level, pos, random);
        }
        if (level.getBlockState(pos).is(this)) {
            level.scheduleTick(pos, this, 1 + random.nextInt(10));
        }
    }
}