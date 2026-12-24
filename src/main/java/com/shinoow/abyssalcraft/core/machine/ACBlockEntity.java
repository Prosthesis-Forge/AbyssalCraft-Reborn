package com.shinoow.abyssalcraft.core.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;

/** Base of the mod's block entities. */
public abstract class ACBlockEntity extends BlockEntityCompat {

    protected ACBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * Flag the block entity dirty and send its update tag to tracking clients. Use for visible state
     * changes (facing, displayed item); pure inventory persistence only needs {@link #setChanged()}.
     */
    protected void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }
}
