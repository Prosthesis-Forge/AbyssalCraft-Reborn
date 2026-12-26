package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.knowledge.Milestones;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.block.BlockCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * One half of the dread altar. Using the upper half on the lower one raises a new lair of Cha'garoth, but only in the
 * mountains of the dreadlands.
 */
public final class DreadAltarBlock extends BlockCompat {

    private static final VoxelShape TOP = box(3.0D, 0.0D, 2.5D, 13.0D, 11.0D, 13.0D);
    /** A bit smaller than the block, so that whoever stands on it or leans against it touches it. */
    private static final VoxelShape BOTTOM_COLLISION = box(0.5D, 0.0D, 0.5D, 15.5D, 15.5D, 15.5D);

    private final boolean top;

    DreadAltarBlock(BlockBehaviour.Properties properties, boolean top) {
        super(properties);
        this.top = top;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return top ? TOP : Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return top ? TOP : BOTTOM_COLLISION;
    }

    @Override
    protected void onTouch(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide()) Infection.dread(entity);
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        BlockPos bottom = pos.below();
        if (!top || !level.getBlockState(bottom).is(StructureContent.DREAD_ALTAR_BOTTOM.get())) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            player.sendSystemMessage(Component.translatable(raiseLair(server, bottom, player)));
        }
        return InteractionCompat.success(level);
    }

    /** Answers with the message for the player. */
    private static String raiseLair(ServerLevel level, BlockPos bottom, Player player) {
        if (level.dimension() != ACDimensions.DREADLANDS || !level.getBiome(bottom).is(ACBiomes.DREADLANDS_MOUNTAINS)) {
            return "message.abyssalcraft.dread_altar.wrong_place";
        }
        BlockPos ground = bottom.below();
        if (!ChagarothLair.fitsBelow(ground, LevelCompat.bottom(level))) return "message.abyssalcraft.dread_altar.too_low";
        level.removeBlock(bottom.above(), false);
        level.removeBlock(bottom, false);
        ChagarothLair.build(level, ground);
        Milestones.LAIR_OPENED.trigger(player, Map.of());
        return "message.abyssalcraft.chagaroth.visitor";
    }
}
