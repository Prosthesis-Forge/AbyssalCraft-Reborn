package com.shinoow.abyssalcraft.content.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;

/** An invisible block that lets out one creature when a player comes near, and then is gone. */
public final class EncounterSpawnerBlock extends Block implements EntityBlock {

    private final Encounter encounter;

    public EncounterSpawnerBlock(BlockBehaviour.Properties properties, Encounter encounter) {
        super(properties);
        this.encounter = encounter;
    }

    public Encounter encounter() {
        return encounter;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EncounterSpawnerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || type != StructureContent.ENCOUNTER_SPAWNER_BE.get() ? null : TickingBlockEntity.serverTicker();
    }
}
