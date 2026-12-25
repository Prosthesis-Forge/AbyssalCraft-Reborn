package com.shinoow.abyssalcraft.core.machine;

import com.shinoow.abyssalcraft.core.block.FacingBlock;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;

/** The block of a {@link Machine}. It faces the player who places it and glows while it works. */
public class MachineBlock extends FacingBlock implements TickingBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final int LIGHT = 14;

    private final Machine machine;

    public MachineBlock(Machine machine) {
        super(BlockFactory.properties().mapColor(MapColor.STONE).strength(2.5F, 12.0F).requiresCorrectToolForDrops()
            .lightLevel(state -> state.getValue(LIT) ? LIGHT : 0));
        this.machine = machine;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (machine.spark() == null || !state.getValue(LIT) || !ACConfig.particleBlock.get()) return;
        Direction front = state.getValue(FACING);
        double side = random.nextDouble() * 0.6D - 0.3D;
        double x = pos.getX() + 0.5D + front.getStepX() * 0.52D + front.getStepZ() * side;
        double y = pos.getY() + random.nextDouble() * 0.375D;
        double z = pos.getZ() + 0.5D + front.getStepZ() * 0.52D + front.getStepX() * side;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        level.addParticle(machine.spark(), x, y, z, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MachineBlockEntity(machine, pos, state);
    }

    @Override
    protected InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return MenuCompat.openAt(level, pos, player);
    }

    @Override
    protected boolean feedsComparators() {
        return true;
    }
}
