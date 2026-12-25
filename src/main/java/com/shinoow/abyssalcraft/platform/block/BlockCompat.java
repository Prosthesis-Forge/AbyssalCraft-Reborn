package com.shinoow.abyssalcraft.platform.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

//? if >=26.1 {
/*import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.redstone.Orientation;
*///?} else {
import net.minecraft.world.level.LevelAccessor;
//?}

//? if <1.21 {
import net.minecraft.world.level.BlockGetter;
//?} else if <26.1 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}

/**
 * A block with the methods whose form depends on the version. What happens to a block entity when its block goes is up
 * to {@link BlockEntityCompat#onBroken}.
 */
@SuppressWarnings("deprecation")
public abstract class BlockCompat extends Block {

    protected BlockCompat(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** A right click with one hand, on both sides. {@code PASS} leaves it to the held item and then to the other hand. */
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    /** An entity is inside the block, on both sides. */
    protected void onTouch(BlockState state, Level level, BlockPos pos, Entity entity) {}

    /** What the block becomes when the block at one side of it changes. */
    protected BlockState afterNeighborChange(BlockState state, LevelReader level, BlockPos pos, Direction side, BlockState neighbor) {
        return state;
    }

    /** A block beside this one changed, and with it perhaps the redstone signal. */
    protected void onNeighborUpdate(Level level, BlockPos pos) {}

    /** A player is about to break the block, and nothing has dropped yet. */
    protected void beforeBreaking(Level level, BlockPos pos, BlockState state, Player player) {}

    /** What the middle mouse button gives. */
    protected ItemStack pickedItem() {
        return new ItemStack(this);
    }

    /** Whether the plants of the overworld grow on a block. */
    protected static boolean isSoil(BlockState ground) {
        //? if >=26.1 {
        /*return ground.is(BlockTags.SUPPORTS_VEGETATION);
        *///?} else {
        return ground.is(BlockTags.DIRT) || ground.is(Blocks.FARMLAND);
        //?}
    }

    /** Whether a comparator reads the block. */
    protected boolean feedsComparators() {
        return false;
    }

    /** What a comparator reads: how full the inventory is. */
    protected int comparatorSignal(Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    public final boolean hasAnalogOutputSignal(BlockState state) {
        return feedsComparators();
    }

    //? if >=26.1 {
    /*@Override
    protected final InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                Player player, InteractionHand hand, BlockHitResult hit) {
        return onUse(state, level, pos, player, hand);
    }

    @Override
    protected final void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                      InsideBlockEffectApplier effects, boolean precise) {
        onTouch(state, level, pos, entity);
    }

    @Override
    protected final BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                           Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        return afterNeighborChange(state, level, pos, side, neighbor);
    }

    @Override
    protected final void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation,
                                         boolean movedByPiston) {
        onNeighborUpdate(level, pos);
    }

    @Override
    protected final void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (feedsComparators()) level.updateNeighbourForOutputSignal(pos, this);
    }

    @Override
    protected final int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        return comparatorSignal(level, pos);
    }

    @Override
    protected final ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return pickedItem();
    }
    *///?} else {
    @Override
    public final void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        onTouch(state, level, pos, entity);
    }

    @Override
    public final BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level,
                                        BlockPos pos, BlockPos neighborPos) {
        return afterNeighborChange(state, level, pos, side, neighbor);
    }

    @Override
    public final void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbor,
                                      boolean movedByPiston) {
        onNeighborUpdate(level, pos);
    }

    @Override
    public final void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level instanceof ServerLevel server) BlockEntityCompat.breakAt(server, pos);
            if (feedsComparators()) level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public final int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return comparatorSignal(level, pos);
    }
    //?}

    //? if <1.21 {
    @Override
    public final InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return onUse(state, level, pos, player, hand);
    }

    @Override
    public final void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        beforeBreaking(level, pos, state, player);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public final ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return pickedItem();
    }
    //?} else {
    /*@Override
    public final BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        beforeBreaking(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }
    *///?}

    //? if >=1.21 && <26.1 {
    /*@Override
    protected final ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                    Player player, InteractionHand hand, BlockHitResult hit) {
        return onUse(state, level, pos, player, hand).consumesAction() ? ItemInteractionResult.sidedSuccess(level.isClientSide())
            : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public final ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return pickedItem();
    }
    *///?}
}
