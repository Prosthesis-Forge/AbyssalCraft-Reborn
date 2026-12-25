package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.block.FacingBlock;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.machine.TickingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** A statue of a Great Old One that charges the energy items of players near it. */
public class DeityStatueBlock extends FacingBlock implements TickingBlock {

    private final DeityType deity;

    public DeityStatueBlock(BlockBehaviour.Properties properties, DeityType deity) {
        super(properties);
        this.deity = deity;
    }

    /** The deity this statue channels. */
    public DeityType deity() {
        return deity;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeityStatueBlockEntity(pos, state);
    }
}
