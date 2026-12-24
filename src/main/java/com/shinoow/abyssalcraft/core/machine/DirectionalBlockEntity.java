package com.shinoow.abyssalcraft.core.machine;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A block entity that stores the direction it faces. */
public class DirectionalBlockEntity extends ACBlockEntity {

    private Direction facing = Direction.NORTH;

    public DirectionalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction getFacing() {
        return facing;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
        markUpdated();
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putByte("Facing", (byte) facing.get3DDataValue());
    }

    @Override
    protected void loadData(DataReader in) {
        facing = Direction.from3DDataValue(in.getByte("Facing", (byte) 0));
    }
}
