package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.building.SummoningStatueBlock;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.world.structure.EncounterSpawnerBlockEntity;
import com.shinoow.abyssalcraft.content.world.structure.StructureContent;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.dev.LevelDevCompat;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.List;

/** Places and breaks the statue of three parts, carries a house somewhere and raises a lair with the dread altar. */
public final class StructureBlockFixture {

    /** Where Cha'garoth waits, seen from the ground under the altar, if the lair looks south. */
    private static final BlockPos LAIR_SPAWNER = new BlockPos(0, -28, -94);
    private static final int SEARCH_RADIUS = 6400;

    private StructureBlockFixture() {}

    public static void run(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        BlockPos pos = new BlockPos(376, LevelCompat.top(overworld) - 40, 328);
        // Only the chunks around the spawn are sure to show the dropped items at once.
        statue(overworld, LevelCompat.spawnPoint(overworld).atY(pos.getY()));
        house(overworld, pos.offset(64, 0, 0));
        dreadAltar(overworld, server.getLevel(ACDimensions.DREADLANDS), pos);
        System.out.println("RR_STRUCTURE_BLOCK_OK");
    }

    private static void statue(ServerLevel level, BlockPos pos) {
        ServerPlayer player = PlayerDevCompat.player(level);
        GameType before = player.gameMode.getGameModeForPlayer();
        BlockPos ground = pos.below();
        level.setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState());
        try {
            level.setBlockAndUpdate(pos.above(2), Blocks.STONE.defaultBlockState());
            place(player, DecoBlocks.SUMMONING_STATUE.get(), ground);
            require(level.isEmptyBlock(pos), "the statue was placed where it has no room");
            level.removeBlock(pos.above(2), false);

            for (SummoningStatueBlock.Part broken : SummoningStatueBlock.Part.values()) {
                for (GameType mode : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
                    player.setGameMode(mode);
                    place(player, DecoBlocks.SUMMONING_STATUE.get(), ground);
                    for (SummoningStatueBlock.Part part : SummoningStatueBlock.Part.values()) {
                        BlockState state = level.getBlockState(pos.above(part.ordinal()));
                        require(state.is(DecoBlocks.SUMMONING_STATUE.get())
                            && state.getValue(SummoningStatueBlock.PART) == part, "the statue has no " + part + " part");
                    }
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
                    player.gameMode.destroyBlock(pos.above(broken.ordinal()));
                    for (int height = 0; height < 3; height++) {
                        require(level.isEmptyBlock(pos.above(height)), "a part of the statue was left without its " + broken);
                    }
                    int expected = mode == GameType.CREATIVE ? 0 : 1;
                    List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4.0D));
                    int dropped = drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum();
                    drops.forEach(Entity::discard);
                    require(dropped == expected, "breaking the " + broken + " part in " + mode + " mode dropped " + dropped);
                }
            }
        } finally {
            player.setGameMode(before);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            level.removeBlock(ground, false);
        }
    }

    private static void house(ServerLevel level, BlockPos pos) {
        LevelCompat.loadChunks(level, pos, 2);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        place(PlayerDevCompat.player(level), StructureContent.HOUSE.get(), pos.below());
        long walls = BlockPos.betweenClosedStream(pos.offset(-9, 0, -23), pos.offset(9, 9, 2))
            .filter(block -> !level.isEmptyBlock(block)).count();
        require(walls > 200 && !level.getBlockState(pos).is(StructureContent.HOUSE.get()), "a house has " + walls + " blocks");
    }

    private static void dreadAltar(ServerLevel overworld, ServerLevel dreadlands, BlockPos pos) {
        altar(overworld, pos);
        use(overworld, pos.above());
        require(overworld.getBlockState(pos).is(StructureContent.DREAD_ALTAR_BOTTOM.get()), "the altar works in the overworld");
        overworld.removeBlock(pos.above(), false);
        overworld.removeBlock(pos, false);

        var mountains = dreadlands.findClosestBiome3d(biome -> biome.is(ACBiomes.DREADLANDS_MOUNTAINS), BlockPos.ZERO.atY(64),
            SEARCH_RADIUS, 32, 64);
        require(mountains != null, "the dreadlands have no mountains");
        BlockPos ground = mountains.getFirst().atY(60);
        LevelCompat.loadChunks(dreadlands, ground, 1);
        // In a reloaded world, the lair of the first run is still here and may look to another side.
        List<BlockPos> spawners = Arrays.stream(Rotation.values()).map(side -> ground.offset(LAIR_SPAWNER.rotate(side))).toList();
        spawners.forEach(spawner -> dreadlands.removeBlock(spawner, false));
        altar(dreadlands, ground.above());
        Mob cow = MobSpawnCompat.create(EntityType.COW, dreadlands);
        LevelDevCompat.touch(dreadlands, ground.above(), cow);
        require(MobEffectCompat.hasEffect(cow, ACEffects.DREAD_PLAGUE), "the altar infects nobody");
        use(dreadlands, ground.above(2));
        require(!dreadlands.getBlockState(ground.above()).is(StructureContent.DREAD_ALTAR_BOTTOM.get())
            && !dreadlands.getBlockState(ground.above(2)).is(StructureContent.DREAD_ALTAR_TOP.get()), "the altar did not vanish");
        long woken = spawners.stream().filter(place ->
            dreadlands.getBlockEntity(place) instanceof EncounterSpawnerBlockEntity spawner && !spawner.isSealed()).count();
        require(woken == 1, "the altar raised " + woken + " lairs");
    }

    private static void altar(ServerLevel level, BlockPos bottom) {
        level.setBlockAndUpdate(bottom, StructureContent.DREAD_ALTAR_BOTTOM.get().defaultBlockState());
        level.setBlockAndUpdate(bottom.above(), StructureContent.DREAD_ALTAR_TOP.get().defaultBlockState());
    }

    private static void place(ServerPlayer player, Block block, BlockPos ground) {
        ItemStack stack = new ItemStack(block);
        stack.useOn(new UseOnContext(((ServerLevel) player.level()), player, InteractionHand.MAIN_HAND, stack, hit(ground)));
    }

    private static void use(ServerLevel level, BlockPos pos) {
        ServerPlayer player = PlayerDevCompat.player(level);
        player.gameMode.useItemOn(player, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit(pos));
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0.0D, 0.5D, 0.0D), Direction.UP, pos, false);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_STRUCTURE_BLOCK_FAIL " + message);
    }
}
