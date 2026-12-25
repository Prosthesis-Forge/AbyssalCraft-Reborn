package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.core.machine.TickingBlock;
import com.shinoow.abyssalcraft.platform.block.BlockCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/** Internal master block formed from monolith stone when a Place of Power activates. */
public final class PlaceOfPowerBaseBlock extends BlockCompat implements TickingBlock {

    public PlaceOfPowerBaseBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlaceOfPowerBaseBlockEntity(pos, state);
    }

    @Override
    protected ItemStack pickedItem() {
        return new ItemStack(BaseBlocks.MONOLITH_STONE.get());
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(BaseBlocks.MONOLITH_STONE.get()));
    }
}
