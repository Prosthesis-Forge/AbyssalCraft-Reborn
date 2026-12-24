package com.shinoow.abyssalcraft.content.creature.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.shoggoth.Shoggoth;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothKind;

/** Layered Shoggoth ooze that slows intruders and recedes under strong light. */
public final class ShoggothOozeBlock extends SnowLayerBlock {

    public ShoggothOozeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof Shoggoth) return;
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.4D, 1.0D, 0.4D));
        if (!level.isClientSide() && entity instanceof LivingEntity living) {
            if (living.tickCount % 60 == 0) {
                DurabilityCompat.damage(living.getItemBySlot(EquipmentSlot.LEGS), 1, living, EquipmentSlot.LEGS);
            }
            if (living.tickCount % 40 == 0) {
                DurabilityCompat.damage(living.getItemBySlot(EquipmentSlot.FEET), 1, living, EquipmentSlot.FEET);
            }
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!ACConfig.oozeExpire.get() || random.nextInt(10) != 0
                || level.getMaxLocalRawBrightness(pos.above()) < 13) return;
        int layers = state.getValue(LAYERS);
        if (layers == 8) {
            level.setBlockAndUpdate(pos, remains(level).defaultBlockState());
        } else if (layers > 1) {
            level.setBlockAndUpdate(pos, state.setValue(LAYERS, layers - 1));
        } else {
            level.removeBlock(pos, false);
        }
    }

    /** What ooze as high as a full block leaves behind. */
    private static Block remains(ServerLevel level) {
        return switch (ShoggothKind.of(level)) {
            case ABYSSAL -> DecoBlocks.ABYSSAL_SAND.get();
            case DREADED -> DecoBlocks.DREADLANDS_DIRT.get();
            case OMOTHOL -> BaseBlocks.OMOTHOL_STONE.get();
            case SHADOW -> BaseBlocks.DARKSTONE.get();
            case OVERWORLD -> level.dimension() == Level.NETHER ? Blocks.NETHERRACK
                : level.dimension() == Level.END ? Blocks.END_STONE : Blocks.DIRT;
        };
    }
}
