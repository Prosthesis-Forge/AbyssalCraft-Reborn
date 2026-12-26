package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.stream.Stream;

/** Lets grass spread and liquid coralium creep, and checks where the plants of the wasteland grow. */
public final class NatureFixture {

    private static final int RANDOM_TICKS = 400;
    private static final int QUIETLY = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private NatureFixture() {}

    public static void run(ServerLevel level) {
        BlockPos pos = new BlockPos(360, LevelCompat.top(level) - 12, 328);
        try {
            grass(level, pos);
            plants(level, pos);
            tilling(level, pos);
            coralium(level, pos);
            calcifiedStone(level, pos);
        } finally {
            cube(pos).forEach(block -> level.setBlock(block, Blocks.AIR.defaultBlockState(), QUIETLY));
        }
        System.out.println("RR_NATURE_OK");
    }

    private static void grass(ServerLevel level, BlockPos pos) {
        Block grass = DecoBlocks.DREADLANDS_GRASS.get();
        for (BlockPos soil : square(pos)) set(level, soil, DecoBlocks.DREADLANDS_DIRT.get());
        set(level, pos, grass);
        tick(level, pos);
        for (BlockPos soil : square(pos)) require(level.getBlockState(soil).is(grass), "the grass did not spread");
    }

    private static void plants(ServerLevel level, BlockPos pos) {
        for (Block plant : List.of(DecoBlocks.LUMINOUS_THISTLE.get(), DecoBlocks.WASTELANDS_THORN.get())) {
            for (Block ground : List.of(DecoBlocks.ABYSSAL_SAND.get(), DecoBlocks.DARKLANDS_GRASS.get(), Blocks.GRASS_BLOCK,
                    DecoBlocks.CALCIFIED_STONE.get())) {
                set(level, pos, ground);
                boolean soft = ground != DecoBlocks.CALCIFIED_STONE.get();
                require(plant.defaultBlockState().canSurvive(level, pos.above()) == soft,
                    plant + (soft ? " does not grow on " : " grows on ") + ground);
            }
        }
    }

    private static void tilling(ServerLevel level, BlockPos pos) {
        ServerPlayer player = PlayerDevCompat.player(level);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        for (Block soil : List.of(DecoBlocks.DREADLANDS_DIRT.get(), DecoBlocks.DREADLANDS_GRASS.get(),
                DecoBlocks.ABYSSAL_SAND.get())) {
            set(level, pos, soil);
            player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
            require(level.getBlockState(pos).is(Blocks.FARMLAND) == (soil != DecoBlocks.ABYSSAL_SAND.get()),
                "a hoe turned " + soil + " into " + level.getBlockState(pos));
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static void coralium(ServerLevel level, BlockPos pos) {
        try (ConfigSwitch spreading = new ConfigSwitch(ACConfig.shouldSpread, option -> ACConfig.shouldSpread = option)) {
            spreading.set(true);
            for (BlockPos stone : square(pos)) set(level, stone, Blocks.STONE);
            level.setBlockAndUpdate(pos, ModFluids.CORALIUM.block().defaultBlockState());
            tick(level, pos);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                require(level.getBlockState(pos.relative(side)).is(BaseBlocks.CORALIUM_STONE.get()),
                    "liquid coralium left " + level.getBlockState(pos.relative(side)));
            }
            level.setBlockAndUpdate(pos.north(), ModFluids.CORALIUM.block().defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
            require(!level.getFluidState(pos.north()).isSource(), "flowing liquid coralium became a source");
            level.setBlockAndUpdate(pos.north(), Blocks.WATER.defaultBlockState());
            require(ModFluids.CORALIUM.is(level.getFluidState(pos.north()).getType()), "liquid coralium left water beside it");
            spreading.set(false);
            for (BlockPos stone : square(pos)) if (!stone.equals(pos)) set(level, stone, Blocks.STONE);
            tick(level, pos);
            require(level.getBlockState(pos.north()).is(Blocks.STONE), "liquid coralium spread although it may not");
        }
    }

    private static void calcifiedStone(ServerLevel level, BlockPos pos) {
        List<ItemStack> drops = Block.getDrops(DecoBlocks.CALCIFIED_STONE.get().defaultBlockState(), level, pos, null,
            null, new ItemStack(Items.DIAMOND_PICKAXE));
        require(!drops.isEmpty() && drops.stream().map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())
            .allMatch(id -> id.equals("crystal_calcium") || id.equals("crystal_shard_calcium")),
            "calcified stone drops " + drops);
    }

    private static void tick(ServerLevel level, BlockPos pos) {
        for (int tick = 0; tick < RANDOM_TICKS; tick++) {
            level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        }
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), QUIETLY);
    }

    private static Iterable<BlockPos> square(BlockPos pos) {
        return BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1));
    }

    private static Stream<BlockPos> cube(BlockPos pos) {
        return BlockPos.betweenClosedStream(pos.offset(-8, -8, -8), pos.offset(8, 2, 8));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_NATURE_FAIL " + message);
    }
}
