package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.core.knowledge.Milestones;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.block.InteractiveBlockCompat;

/** The lock at the entrance to the lair of Cha'garoth. A Sealing Key opens it once and is used up. */
public final class SealingLockBlock extends InteractiveBlockCompat {

    public static final BooleanProperty LOCKED = BooleanProperty.create("locked");
    private static final VoxelShape SHAPE = box(3.2D, 0.0D, 3.2D, 12.8D, 15.2D, 12.8D);

    public SealingLockBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(LOCKED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOCKED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(LOCKED) ? SHAPE : Shapes.empty();
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player) {
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult onUseItem(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand) {
        if (!state.getValue(LOCKED) || !stack.is(RitualItems.SEALING_KEY.get())) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) open(server, pos, player, stack);
        return InteractionCompat.success(level);
    }

    private static void open(ServerLevel level, BlockPos pos, Player player, ItemStack key) {
        if (!ChagarothLair.open(level, pos)) {
            player.displayClientMessage(Component.translatable("message.abyssalcraft.sealing_lock.nothing_behind"), true);
            return;
        }
        level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("message.abyssalcraft.chagaroth.visitor"), false);
        if (!player.getAbilities().instabuild) key.shrink(1);
        Milestones.LAIR_OPENED.trigger(player, Map.of());
    }
}
