package com.shinoow.abyssalcraft.content.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A house to carry around: placed by somebody, it becomes the ethaxium house of the ritual, with the door here. */
public final class HouseBlock extends Block {

    private static final VoxelShape SHAPE = box(3.0D, 0.0D, 3.0D, 13.0D, 13.0D, 13.0D);

    HouseBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!(level instanceof ServerLevel server)) return;
        server.removeBlock(pos, false);
        StructureLayout.build(server, pos, OmotholBuildings::house);
    }
}
