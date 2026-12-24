package com.shinoow.abyssalcraft.core.machine;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.platform.block.InteractiveBlockCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

/** A block that keeps its Potential Energy when it is broken and placed again. */
public abstract class EnergyDropBlock extends InteractiveBlockCompat {

    /** Where the item of the block stores its energy. */
    public static final String ENERGY_KEY = "PotEnergy";

    protected EnergyDropBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        Object blockEntity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        float energy = blockEntity instanceof IEnergyContainer container ? container.getContainedEnergy() : 0.0F;
        return List.of(stackWithEnergy(state, energy));
    }

    public static ItemStack stackWithEnergy(BlockState state, float energy) {
        ItemStack stack = new ItemStack(state.getBlock());
        if (energy > 0) {
            ItemDataCompat.putFloat(stack, ENERGY_KEY, energy);
        }
        return stack;
    }
}
