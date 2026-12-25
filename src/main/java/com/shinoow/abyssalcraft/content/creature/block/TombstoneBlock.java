package com.shinoow.abyssalcraft.content.creature.block;

import com.shinoow.abyssalcraft.content.building.DecoFacingBlock;
import com.shinoow.abyssalcraft.core.machine.TickingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/** A tombstone that raises ghouls at night. */
public final class TombstoneBlock extends DecoFacingBlock implements TickingBlock {

    private final Supplier<EntityType<? extends Mob>> ghoul;

    public TombstoneBlock(Properties properties, Supplier<EntityType<? extends Mob>> ghoul) {
        super(properties, TOMBSTONE);
        this.ghoul = ghoul;
    }

    EntityType<? extends Mob> ghoul() {
        return ghoul.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TombstoneBlockEntity(pos, state);
    }
}
