package com.shinoow.abyssalcraft.content.machine.brewing;

import com.shinoow.abyssalcraft.core.block.FacingBlock;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.machine.TickingBlock;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** The sequential brewing stand. It pushes finished potions towards the side it faces. */
public class BrewingStandBlock extends FacingBlock implements TickingBlock {


    public BrewingStandBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ACConfig.particleBlock.get()) return;
        level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.4D + random.nextDouble() * 0.2D,
            pos.getY() + 0.7D + random.nextDouble() * 0.3D, pos.getZ() + 0.4D + random.nextDouble() * 0.2D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BrewingStandBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return MenuCompat.openAt(level, pos, player);
    }

    @Override
    protected boolean feedsComparators() {
        return true;
    }
}
