package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

//? if >=1.21 {
/*import net.minecraft.world.level.LevelReader;
*///?} else {
import net.minecraft.world.level.BlockGetter;
//?}

/** A block that gives another item when it is picked with the middle mouse button. */
public abstract class PickBlockCompat extends Block {

    protected PickBlockCompat(Properties properties) {
        super(properties);
    }

    protected abstract ItemStack pickedItem();

    //? if >=1.21 {
    /*@Override
    public final ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return pickedItem();
    }
    *///?} else {
    @Override
    public final ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return pickedItem();
    }
    //?}
}
