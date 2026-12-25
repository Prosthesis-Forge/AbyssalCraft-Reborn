package com.shinoow.abyssalcraft.content.building;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.block.ColoredBlockItem;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * The building families: stones, bricks, woods and their stairs, slabs, walls and fences. A full block is declared
 * before the stairs that copy its properties.
 */
public final class BaseBlocks {

    private BaseBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    private static BlockBehaviour.Properties planks(MapColor color) {
        return BlockFactory.properties().mapColor(color).strength(2.0F, 5.0F).sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties log(MapColor color, float resistance) {
        return BlockFactory.properties().mapColor(color).strength(2.0F, resistance).sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties leaves(MapColor color) {
        return BlockFactory.properties().mapColor(color).strength(0.2F, 1.0F).sound(SoundType.GRASS).randomTicks().noOcclusion();
    }

    /** Register a block + its {@link BlockItem} under the same name. */
    private static <T extends Block> Supplier<T> reg(String name, Supplier<T> factory) {
        Supplier<T> block = BLOCKS.register(name, factory);
        ChatFormatting color = colorFor(name);
        ITEMS.register(name, () -> color == null
            ? new BlockItem(block.get(), ItemCompat.properties())
            : new ColoredBlockItem(block.get(), ItemCompat.properties(), color));
        return block;
    }

    private static ChatFormatting colorFor(String name) {
        if (name.contains("dark_ethaxium")) return ChatFormatting.DARK_RED;
        if (name.contains("ethaxium")) return ChatFormatting.AQUA;
        if (name.equals("abyssal_stone") || name.startsWith("abyssal_stone_brick")
                || name.startsWith("chiseled_abyssal_stone_brick")
            || name.startsWith("cracked_abyssal_stone_brick")
            || name.equals("abyssal_stone_button")
            || name.equals("abyssal_stone_pressure_plate")) return ChatFormatting.BLUE;
        return null;
    }

    /** Registers a block made of a stone. */
    private static <T extends Block> Supplier<T> stone(Stone stone, String name,
                                                       Function<BlockBehaviour.Properties, T> factory) {
        stone.add(name);
        return reg(name, () -> factory.apply(stone.properties()));
    }

    private static Supplier<Block> stone(Stone stone, String name) {
        return stone(stone, name, Block::new);
    }

    /** A cobblestone, which is harder than the stone. */
    private static Supplier<Block> cobblestone(Stone stone, String name) {
        stone.add(name);
        return reg(name, () -> new Block(stone.cobblestone()));
    }

    private static Supplier<SlabBlock> stoneSlab(Stone stone, String name) {
        return stone(stone, name, SlabBlock::new);
    }

    private static Supplier<StairBlock> stoneStairs(Stone stone, String name, Supplier<? extends Block> base) {
        return stone(stone, name, properties -> new StairBlock(base.get().defaultBlockState(), properties));
    }

    private static Supplier<WallBlock> stoneWall(Stone stone, String name) {
        return stone(stone, name, WallBlock::new);
    }

    private static Supplier<FenceBlock> stoneFence(Stone stone, String name) {
        return stone(stone, name, FenceBlock::new);
    }

    // Darkstone
    public static final Supplier<Block> DARKSTONE = stone(Stone.DARKSTONE, "darkstone");
    public static final Supplier<Block> DARKSTONE_COBBLESTONE = cobblestone(Stone.DARKSTONE, "darkstone_cobblestone");
    public static final Supplier<Block> DARKSTONE_BRICK = stone(Stone.DARKSTONE, "darkstone_brick");
    public static final Supplier<Block> CHISELED_DARKSTONE_BRICK = stone(Stone.DARKSTONE, "chiseled_darkstone_brick");
    public static final Supplier<Block> CRACKED_DARKSTONE_BRICK = stone(Stone.DARKSTONE, "cracked_darkstone_brick");
    public static final Supplier<Block> GLOWING_DARKSTONE_BRICKS =
        reg("glowing_darkstone_bricks", () -> new Block(BlockFactory.properties()
            .mapColor(MapColor.COLOR_BLACK).strength(55.0F, 3000.0F).lightLevel(state -> 15).requiresCorrectToolForDrops()));
    public static final Supplier<SlabBlock> DARKSTONE_SLAB = stoneSlab(Stone.DARKSTONE, "darkstone_slab");
    public static final Supplier<SlabBlock> DARKSTONE_BRICK_SLAB = stoneSlab(Stone.DARKSTONE, "darkstone_brick_slab");
    public static final Supplier<SlabBlock> DARKSTONE_COBBLESTONE_SLAB = stoneSlab(Stone.DARKSTONE, "darkstone_cobblestone_slab");
    public static final Supplier<StairBlock> DARKSTONE_BRICK_STAIRS = stoneStairs(Stone.DARKSTONE, "darkstone_brick_stairs", DARKSTONE_BRICK);
    public static final Supplier<StairBlock> DARKSTONE_COBBLESTONE_STAIRS = stoneStairs(Stone.DARKSTONE, "darkstone_cobblestone_stairs", DARKSTONE_COBBLESTONE);
    public static final Supplier<WallBlock> DARKSTONE_COBBLESTONE_WALL = stoneWall(Stone.DARKSTONE, "darkstone_cobblestone_wall");
    public static final Supplier<FenceBlock> DARKSTONE_BRICK_FENCE = stoneFence(Stone.DARKSTONE, "darkstone_brick_fence");

    // Abyssal stone
    public static final Supplier<Block> ABYSSAL_STONE = stone(Stone.ABYSSAL, "abyssal_stone");
    public static final Supplier<Block> ABYSSAL_COBBLESTONE = cobblestone(Stone.ABYSSAL, "abyssal_cobblestone");
    public static final Supplier<Block> ABYSSAL_STONE_BRICK = stone(Stone.ABYSSAL, "abyssal_stone_brick");
    public static final Supplier<Block> CHISELED_ABYSSAL_STONE_BRICK = stone(Stone.ABYSSAL, "chiseled_abyssal_stone_brick");
    public static final Supplier<Block> CRACKED_ABYSSAL_STONE_BRICK = stone(Stone.ABYSSAL, "cracked_abyssal_stone_brick");
    public static final Supplier<SlabBlock> ABYSSAL_STONE_BRICK_SLAB = stoneSlab(Stone.ABYSSAL, "abyssal_stone_brick_slab");
    public static final Supplier<SlabBlock> ABYSSAL_COBBLESTONE_SLAB = stoneSlab(Stone.ABYSSAL, "abyssal_cobblestone_slab");
    public static final Supplier<StairBlock> ABYSSAL_STONE_BRICK_STAIRS = stoneStairs(Stone.ABYSSAL, "abyssal_stone_brick_stairs", ABYSSAL_STONE_BRICK);
    public static final Supplier<StairBlock> ABYSSAL_COBBLESTONE_STAIRS = stoneStairs(Stone.ABYSSAL, "abyssal_cobblestone_stairs", ABYSSAL_COBBLESTONE);
    public static final Supplier<WallBlock> ABYSSAL_COBBLESTONE_WALL = stoneWall(Stone.ABYSSAL, "abyssal_cobblestone_wall");
    public static final Supplier<FenceBlock> ABYSSAL_STONE_BRICK_FENCE = stoneFence(Stone.ABYSSAL, "abyssal_stone_brick_fence");

    // Dreadstone
    public static final Supplier<Block> DREADSTONE = stone(Stone.DREADSTONE, "dreadstone");
    public static final Supplier<Block> DREADSTONE_COBBLESTONE = cobblestone(Stone.DREADSTONE, "dreadstone_cobblestone");
    public static final Supplier<Block> DREADSTONE_BRICK = stone(Stone.DREADSTONE, "dreadstone_brick");
    public static final Supplier<Block> CHISELED_DREADSTONE_BRICK = stone(Stone.DREADSTONE, "chiseled_dreadstone_brick");
    public static final Supplier<Block> CRACKED_DREADSTONE_BRICK = stone(Stone.DREADSTONE, "cracked_dreadstone_brick");
    public static final Supplier<SlabBlock> DREADSTONE_BRICK_SLAB = stoneSlab(Stone.DREADSTONE, "dreadstone_brick_slab");
    public static final Supplier<SlabBlock> DREADSTONE_COBBLESTONE_SLAB = stoneSlab(Stone.DREADSTONE, "dreadstone_cobblestone_slab");
    public static final Supplier<StairBlock> DREADSTONE_BRICK_STAIRS = stoneStairs(Stone.DREADSTONE, "dreadstone_brick_stairs", DREADSTONE_BRICK);
    public static final Supplier<StairBlock> DREADSTONE_COBBLESTONE_STAIRS = stoneStairs(Stone.DREADSTONE, "dreadstone_cobblestone_stairs", DREADSTONE_COBBLESTONE);
    public static final Supplier<WallBlock> DREADSTONE_COBBLESTONE_WALL = stoneWall(Stone.DREADSTONE, "dreadstone_cobblestone_wall");
    public static final Supplier<FenceBlock> DREADSTONE_BRICK_FENCE = stoneFence(Stone.DREADSTONE, "dreadstone_brick_fence");

    // Elysian stone
    public static final Supplier<Block> ELYSIAN_STONE = stone(Stone.ELYSIAN, "elysian_stone");
    public static final Supplier<Block> ELYSIAN_COBBLESTONE = cobblestone(Stone.ELYSIAN, "elysian_cobblestone");
    public static final Supplier<Block> ELYSIAN_STONE_BRICK = stone(Stone.ELYSIAN, "elysian_stone_brick");
    public static final Supplier<Block> CHISELED_ELYSIAN_STONE_BRICK = stone(Stone.ELYSIAN, "chiseled_elysian_stone_brick");
    public static final Supplier<Block> CRACKED_ELYSIAN_STONE_BRICK = stone(Stone.ELYSIAN, "cracked_elysian_stone_brick");
    public static final Supplier<SlabBlock> ELYSIAN_STONE_BRICK_SLAB = stoneSlab(Stone.ELYSIAN, "elysian_stone_brick_slab");
    public static final Supplier<SlabBlock> ELYSIAN_COBBLESTONE_SLAB = stoneSlab(Stone.ELYSIAN, "elysian_cobblestone_slab");
    public static final Supplier<StairBlock> ELYSIAN_STONE_BRICK_STAIRS = stoneStairs(Stone.ELYSIAN, "elysian_stone_brick_stairs", ELYSIAN_STONE_BRICK);
    public static final Supplier<StairBlock> ELYSIAN_COBBLESTONE_STAIRS = stoneStairs(Stone.ELYSIAN, "elysian_cobblestone_stairs", ELYSIAN_COBBLESTONE);
    public static final Supplier<WallBlock> ELYSIAN_COBBLESTONE_WALL = stoneWall(Stone.ELYSIAN, "elysian_cobblestone_wall");
    public static final Supplier<FenceBlock> ELYSIAN_STONE_BRICK_FENCE = stoneFence(Stone.ELYSIAN, "elysian_stone_brick_fence");

    // Coralium stone
    public static final Supplier<Block> CORALIUM_STONE = stone(Stone.CORALIUM, "coralium_stone");
    public static final Supplier<Block> CORALIUM_COBBLESTONE = cobblestone(Stone.CORALIUM, "coralium_cobblestone");
    public static final Supplier<Block> CORALIUM_STONE_BRICK = stone(Stone.CORALIUM, "coralium_stone_brick");
    public static final Supplier<Block> CHISELED_CORALIUM_STONE_BRICK = stone(Stone.CORALIUM, "chiseled_coralium_stone_brick");
    public static final Supplier<Block> CRACKED_CORALIUM_STONE_BRICK = stone(Stone.CORALIUM, "cracked_coralium_stone_brick");
    public static final Supplier<SlabBlock> CORALIUM_STONE_BRICK_SLAB = stoneSlab(Stone.CORALIUM, "coralium_stone_brick_slab");
    public static final Supplier<SlabBlock> CORALIUM_COBBLESTONE_SLAB = stoneSlab(Stone.CORALIUM, "coralium_cobblestone_slab");
    public static final Supplier<StairBlock> CORALIUM_STONE_BRICK_STAIRS = stoneStairs(Stone.CORALIUM, "coralium_stone_brick_stairs", CORALIUM_STONE_BRICK);
    public static final Supplier<StairBlock> CORALIUM_COBBLESTONE_STAIRS = stoneStairs(Stone.CORALIUM, "coralium_cobblestone_stairs", CORALIUM_COBBLESTONE);
    public static final Supplier<WallBlock> CORALIUM_COBBLESTONE_WALL = stoneWall(Stone.CORALIUM, "coralium_cobblestone_wall");
    public static final Supplier<FenceBlock> CORALIUM_STONE_BRICK_FENCE = stoneFence(Stone.CORALIUM, "coralium_stone_brick_fence");

    // Ethaxium
    public static final Supplier<Block> ETHAXIUM = stone(Stone.ETHAXIUM, "ethaxium");
    public static final Supplier<Block> ETHAXIUM_BRICKS = stone(Stone.ETHAXIUM, "ethaxium_bricks");
    public static final Supplier<Block> CHISELED_ETHAXIUM_BRICK = stone(Stone.ETHAXIUM, "chiseled_ethaxium_brick");
    public static final Supplier<Block> CRACKED_ETHAXIUM_BRICK = stone(Stone.ETHAXIUM, "cracked_ethaxium_brick");
    public static final Supplier<RotatedPillarBlock> ETHAXIUM_PILLAR = stone(Stone.ETHAXIUM, "ethaxium_pillar", RotatedPillarBlock::new);
    public static final Supplier<SlabBlock> ETHAXIUM_BRICK_SLAB = stoneSlab(Stone.ETHAXIUM, "ethaxium_brick_slab");
    public static final Supplier<StairBlock> ETHAXIUM_BRICK_STAIRS = stoneStairs(Stone.ETHAXIUM, "ethaxium_brick_stairs", ETHAXIUM_BRICKS);
    public static final Supplier<FenceBlock> ETHAXIUM_BRICK_FENCE = stoneFence(Stone.ETHAXIUM, "ethaxium_brick_fence");

    // Dark ethaxium
    public static final Supplier<Block> DARK_ETHAXIUM_BRICK = stone(Stone.DARK_ETHAXIUM, "dark_ethaxium_brick");
    public static final Supplier<Block> CHISELED_DARK_ETHAXIUM_BRICK = stone(Stone.DARK_ETHAXIUM, "chiseled_dark_ethaxium_brick");
    public static final Supplier<Block> CRACKED_DARK_ETHAXIUM_BRICK = stone(Stone.DARK_ETHAXIUM, "cracked_dark_ethaxium_brick");
    public static final Supplier<RotatedPillarBlock> DARK_ETHAXIUM_PILLAR = stone(Stone.DARK_ETHAXIUM, "dark_ethaxium_pillar", RotatedPillarBlock::new);
    public static final Supplier<SlabBlock> DARK_ETHAXIUM_BRICK_SLAB = stoneSlab(Stone.DARK_ETHAXIUM, "dark_ethaxium_brick_slab");
    public static final Supplier<StairBlock> DARK_ETHAXIUM_BRICK_STAIRS = stoneStairs(Stone.DARK_ETHAXIUM, "dark_ethaxium_brick_stairs", DARK_ETHAXIUM_BRICK);
    public static final Supplier<FenceBlock> DARK_ETHAXIUM_BRICK_FENCE = stoneFence(Stone.DARK_ETHAXIUM, "dark_ethaxium_brick_fence");

    // Omothol / Monolith stone
    public static final Supplier<Block> OMOTHOL_STONE = stone(Stone.OMOTHOL, "omothol_stone");
    public static final Supplier<Block> MONOLITH_STONE = stone(Stone.MONOLITH, "monolith_stone");

    // Darklands oak (wood)
    public static final Supplier<LeavesBlock> DARKLANDS_OAK_LEAVES = reg("darklands_oak_leaves", () -> BlockFactory.leaves(leaves(MapColor.COLOR_CYAN), MapColor.COLOR_CYAN));
    public static final Supplier<RotatedPillarBlock> DARKLANDS_OAK_LOG = reg("darklands_oak_log", () -> new RotatedPillarBlock(log(MapColor.COLOR_BROWN, 1.0F)));
    public static final Supplier<Block> DARKLANDS_OAK_PLANKS = reg("darklands_oak_planks", () -> new Block(planks(MapColor.COLOR_BROWN)));
    public static final Supplier<SlabBlock> DARKLANDS_OAK_SLAB = reg("darklands_oak_slab", () -> new SlabBlock(planks(MapColor.COLOR_BROWN)));
    public static final Supplier<StairBlock> DARKLANDS_OAK_STAIRS =
        reg("darklands_oak_stairs", () -> new StairBlock(DARKLANDS_OAK_PLANKS.get().defaultBlockState(), planks(MapColor.COLOR_BROWN)));
    public static final Supplier<FenceBlock> DARKLANDS_OAK_FENCE = reg("darklands_oak_fence", () -> new FenceBlock(planks(MapColor.COLOR_BROWN)));

    // Dreadwood
    public static final Supplier<LeavesBlock> DREADWOOD_LEAVES = reg("dreadwood_leaves", () -> BlockFactory.leaves(leaves(MapColor.COLOR_RED), MapColor.COLOR_RED));
    public static final Supplier<RotatedPillarBlock> DREADWOOD_LOG = reg("dreadwood_log", () -> new RotatedPillarBlock(log(MapColor.COLOR_RED, 12.0F)));
    public static final Supplier<Block> DREADWOOD_PLANKS = reg("dreadwood_planks", () -> new Block(planks(MapColor.COLOR_RED)));
    public static final Supplier<SlabBlock> DREADWOOD_SLAB = reg("dreadwood_slab", () -> new SlabBlock(planks(MapColor.COLOR_RED)));
    public static final Supplier<StairBlock> DREADWOOD_STAIRS =
        reg("dreadwood_stairs", () -> new StairBlock(DREADWOOD_PLANKS.get().defaultBlockState(), planks(MapColor.COLOR_RED)));
    public static final Supplier<FenceBlock> DREADWOOD_FENCE = reg("dreadwood_fence", () -> new FenceBlock(planks(MapColor.COLOR_RED)));

    // Abyssal Swamp dead tree
    public static final Supplier<RotatedPillarBlock> DEAD_TREE_LOG =
        reg("dead_tree_log", () -> new RotatedPillarBlock(log(MapColor.COLOR_GREEN, 1.0F)));

    /** The properties of a button or a pressure plate of stone. */
    private static BlockBehaviour.Properties stonePart(float hardness) {
        return BlockFactory.properties().mapColor(MapColor.STONE).noCollission().strength(hardness, 12.0F).requiresCorrectToolForDrops().sound(SoundType.STONE);
    }

    /** The properties of a button or a pressure plate of wood. */
    private static BlockBehaviour.Properties woodPart(MapColor color) {
        return BlockFactory.properties().mapColor(color).noCollission().strength(0.5F).sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties doorProps(MapColor color) {
        return BlockFactory.properties().mapColor(color).strength(3.0F, 15.0F).sound(SoundType.WOOD).noOcclusion();
    }

    private static BlockBehaviour.Properties saplingProps() {
        return BlockFactory.properties().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS);
    }

    // Buttons (stone: 20 ticks, arrows can't press; wood: 30 ticks, arrows can)
    public static final Supplier<ButtonBlock> DARKSTONE_BUTTON =
        reg("darkstone_button", () -> BlockFactory.button(stonePart(0.6F), BlockSetType.STONE, 20, false));
    public static final Supplier<ButtonBlock> ABYSSAL_STONE_BUTTON =
        reg("abyssal_stone_button", () -> BlockFactory.button(stonePart(0.8F), BlockSetType.STONE, 20, false));
    public static final Supplier<ButtonBlock> CORALIUM_STONE_BUTTON =
        reg("coralium_stone_button", () -> BlockFactory.button(stonePart(0.6F), BlockSetType.STONE, 20, false));
    public static final Supplier<ButtonBlock> DARKLANDS_OAK_BUTTON =
        reg("darklands_oak_button", () -> BlockFactory.button(woodPart(MapColor.COLOR_BROWN), BlockSetType.OAK, 30, true));
    public static final Supplier<ButtonBlock> DREADWOOD_BUTTON =
        reg("dreadwood_button", () -> BlockFactory.button(woodPart(MapColor.COLOR_RED), BlockSetType.OAK, 30, true));

    // Pressure plates
    public static final Supplier<PressurePlateBlock> DARKSTONE_PRESSURE_PLATE =
        reg("darkstone_pressure_plate", () -> BlockFactory.pressurePlate(stonePart(0.6F), BlockSetType.STONE));
    public static final Supplier<PressurePlateBlock> ABYSSAL_STONE_PRESSURE_PLATE =
        reg("abyssal_stone_pressure_plate", () -> BlockFactory.pressurePlate(stonePart(0.8F), BlockSetType.STONE));
    public static final Supplier<PressurePlateBlock> CORALIUM_STONE_PRESSURE_PLATE =
        reg("coralium_stone_pressure_plate", () -> BlockFactory.pressurePlate(stonePart(0.6F), BlockSetType.STONE));
    public static final Supplier<PressurePlateBlock> DARKLANDS_OAK_PRESSURE_PLATE =
        reg("darklands_oak_pressure_plate", () -> BlockFactory.pressurePlate(woodPart(MapColor.COLOR_BROWN), BlockSetType.OAK));
    public static final Supplier<PressurePlateBlock> DREADWOOD_PRESSURE_PLATE =
        reg("dreadwood_pressure_plate", () -> BlockFactory.pressurePlate(woodPart(MapColor.COLOR_RED), BlockSetType.OAK));

    // Saplings
    public static final Supplier<SaplingBlock> DARKLANDS_OAK_SAPLING =
        reg("darklands_oak_sapling", () -> BlockFactory.sapling(saplingProps(), "darklands_tree"));
    public static final Supplier<SaplingBlock> DREADWOOD_SAPLING =
        reg("dreadwood_sapling", () -> BlockFactory.sapling(saplingProps(), "dreadlands_tree"));

    // Doors
    public static final Supplier<DoorBlock> DARKLANDS_OAK_DOOR =
        reg("darklands_oak_door", () -> BlockFactory.door(doorProps(MapColor.COLOR_BROWN), BlockSetType.OAK));
    public static final Supplier<DoorBlock> DREADWOOD_DOOR =
        reg("dreadwood_door", () -> BlockFactory.door(doorProps(MapColor.COLOR_RED), BlockSetType.OAK));

    // Fence gates
    public static final Supplier<FenceGateBlock> DARKLANDS_OAK_FENCE_GATE =
        reg("darklands_oak_fence_gate", () -> BlockFactory.fenceGate(planks(MapColor.COLOR_BROWN), WoodType.OAK));
    public static final Supplier<FenceGateBlock> DREADWOOD_FENCE_GATE =
        reg("dreadwood_fence_gate", () -> BlockFactory.fenceGate(planks(MapColor.COLOR_RED), WoodType.OAK));

    /** Lets fire spread to the wood and burn it. */
    public static void setFlammable() {
        Stream.of(DARKLANDS_OAK_PLANKS, DARKLANDS_OAK_SLAB, DARKLANDS_OAK_STAIRS, DARKLANDS_OAK_FENCE, DARKLANDS_OAK_FENCE_GATE,
                DREADWOOD_PLANKS, DREADWOOD_SLAB, DREADWOOD_STAIRS, DREADWOOD_FENCE, DREADWOOD_FENCE_GATE)
            .forEach(block -> BlockFactory.setFlammable(block.get(), 5, 20));
        Stream.of(DARKLANDS_OAK_LOG, DREADWOOD_LOG, DEAD_TREE_LOG).forEach(block -> BlockFactory.setFlammable(block.get(), 5, 5));
        Stream.of(DARKLANDS_OAK_LEAVES, DREADWOOD_LEAVES).forEach(block -> BlockFactory.setFlammable(block.get(), 30, 60));
    }
}
