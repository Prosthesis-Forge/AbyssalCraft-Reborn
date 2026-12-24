package com.shinoow.abyssalcraft.content.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.energy.EnergyTier;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.core.energy.PEUtils;

/** Takes energy from the block behind it and sends it to the first one in front that holds energy. */
public class EnergyRelayBlockEntity extends EnergyBlockEntity implements TickingBlockEntity {

    private static final int DRAW_INTERVAL = 20;
    private static final int SEND_INTERVAL = 40;

    public EnergyRelayBlockEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.ENERGY_RELAY_BE.get(), pos, state, tier(state).relayCapacity());
    }

    private static EnergyTier tier(BlockState state) {
        return ((EnergyRelayBlock) state.getBlock()).tier();
    }

    @Override
    public void serverTick() {
        long time = level.getGameTime();
        if (time % DRAW_INTERVAL != 0 || level.hasNeighborSignal(worldPosition)) return;
        Direction facing = getBlockState().getValue(BlockStateProperties.FACING);
        EnergyTier tier = tier(getBlockState());
        if (level.getBlockEntity(worldPosition.relative(facing.getOpposite())) instanceof IEnergyContainer source) {
            PEUtils.transfer(source, this, tier.relayDrainQuanta());
        }
        if (time % SEND_INTERVAL == 0 && canTransferPE()) send(facing, tier);
    }

    /** Sends energy ahead, up to the first block that holds energy or stands in the way. */
    private void send(Direction facing, EnergyTier tier) {
        for (int distance = 1; distance <= tier.relayRange(); distance++) {
            BlockPos ahead = worldPosition.relative(facing, distance);
            if (level.getBlockEntity(ahead) instanceof IEnergyContainer target) {
                if (PEUtils.transfer(this, target, tier.transferQuanta()) > 0) PEUtils.broadcastPEStream(level, worldPosition, ahead);
                return;
            }
            if (level.getBlockState(ahead).isCollisionShapeFullBlock(level, ahead)) return;
        }
    }
}
