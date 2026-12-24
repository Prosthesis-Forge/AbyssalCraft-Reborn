package com.shinoow.abyssalcraft.content.creature.block;

import java.util.function.Supplier;

import com.shinoow.abyssalcraft.content.building.DecoFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A tombstone that raises ghouls at night. */
public final class TombstoneBlock extends DecoFacingBlock implements EntityBlock {

    private final Supplier<EntityType<? extends Mob>> ghoul;

    public TombstoneBlock(Properties properties, Supplier<EntityType<? extends Mob>> ghoul) {
        super(properties, ShapeKind.TOMBSTONE);
        this.ghoul = ghoul;
    }

    EntityType<? extends Mob> ghoul() {
        return ghoul.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TombstoneBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide || type != TombstoneBlocks.BLOCK_ENTITY.get()) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<TombstoneBlockEntity>)
            (tickerLevel, pos, tickerState, tombstone) ->
                TombstoneBlockEntity.serverTick((ServerLevel) tickerLevel, pos, tickerState, tombstone);
    }
}