package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

//? if >=26.1 {
/*import net.minecraft.world.entity.InsideBlockEffectApplier;
*///?}

/** A block that lies in layers like snow. */
public abstract class LayerBlockCompat extends SnowLayerBlock {

    protected LayerBlockCompat(Properties properties) {
        super(properties);
    }

    /** An entity is inside the block, on both sides. */
    protected void onTouch(Level level, Entity entity) {}

    //? if >=26.1 {
    /*@Override
    protected final void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                      InsideBlockEffectApplier effects, boolean precise) {
        onTouch(level, entity);
    }
    *///?} else {
    @Override
    public final void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        onTouch(level, entity);
    }
    //?}
}
