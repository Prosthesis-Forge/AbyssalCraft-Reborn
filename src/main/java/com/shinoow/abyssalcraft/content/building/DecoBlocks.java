package com.shinoow.abyssalcraft.content.building;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.core.block.ColoredBlockItem;
import com.shinoow.abyssalcraft.core.block.FacingShape;

/**
 * Statues, murals, tombstones, metal blocks, the ground of the Darklands, the Dreadlands and the purged land, abyssal
 * sand and glass, and the plants of the wasteland.
 */
public final class DecoBlocks {

    private DecoBlocks() {}

    /** {@code minecraft:block} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);

    /** {@code minecraft:item} registrar for the block items. */
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    // Decorative deity statues
    public static final Supplier<Block> DECORATIVE_CTHULHU_STATUE = facing("decorative_cthulhu_statue", MapColor.STONE, 6.0F, 12.0F, DecoFacingBlock.STATUE);
    public static final Supplier<Block> DECORATIVE_HASTUR_STATUE = facing("decorative_hastur_statue", MapColor.STONE, 6.0F, 12.0F, DecoFacingBlock.STATUE);
    public static final Supplier<Block> DECORATIVE_JZAHAR_STATUE = facing("decorative_jzahar_statue", MapColor.STONE, 6.0F, 12.0F, DecoFacingBlock.STATUE);
    public static final Supplier<Block> DECORATIVE_AZATHOTH_STATUE = facing("decorative_azathoth_statue", MapColor.STONE, 6.0F, 12.0F, DecoFacingBlock.STATUE);
    public static final Supplier<Block> DECORATIVE_NYARLATHOTEP_STATUE = facing("decorative_nyarlathotep_statue", MapColor.STONE, 6.0F, 12.0F, DecoFacingBlock.STATUE);
    public static final Supplier<Block> DECORATIVE_YOG_SOTHOTH_STATUE = facing("decorative_yog_sothoth_statue", MapColor.STONE, 6.0F, 12.0F, DecoFacingBlock.STATUE);
    public static final Supplier<Block> DECORATIVE_SHUB_NIGGURATH_STATUE = facing("decorative_shub_niggurath_statue", MapColor.STONE, 6.0F, 12.0F, DecoFacingBlock.STATUE);

    // Mural (facing; 5.0 / 10.0)
    public static final Supplier<Block> MURAL = facing("mural", MapColor.COLOR_BLACK, 5.0F, 10.0F, DecoFacingBlock.MURAL);

    // The old altar and the statue of three parts
    public static final Supplier<Block> ALTAR = blocked("altar", () -> new ShapedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
        .strength(4.0F, 300.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion(),
        Block.box(1.5D, 0.0D, 1.5D, 14.5D, 11.0D, 14.5D)));
    public static final Supplier<Block> SUMMONING_STATUE = blocked("summoning_statue", () -> new SummoningStatueBlock(
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5F, 20.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)
            .noOcclusion().pushReaction(PushReaction.BLOCK)));

    // Nine ingots each
    public static final Supplier<Block> BLOCK_OF_ABYSSALNITE = metal("block_of_abyssalnite", MapColor.COLOR_PURPLE);
    public static final Supplier<Block> BLOCK_OF_REFINED_CORALIUM = metal("block_of_refined_coralium", MapColor.COLOR_CYAN);
    public static final Supplier<Block> BLOCK_OF_DREADIUM = metal("block_of_dreadium", MapColor.COLOR_RED);
    public static final Supplier<Block> BLOCK_OF_ETHAXIUM = metal("block_of_ethaxium", MapColor.WOOL);

    // Ground blocks
    public static final Supplier<Block> DARKLANDS_GRASS = blocked("darklands_grass", () -> SpreadingGrassBlock.darklands(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.4F).sound(SoundType.GRASS), () -> Blocks.DIRT));
    public static final Supplier<Block> DREADLANDS_DIRT = blocked("dreadlands_dirt", () -> new Block(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.GRAVEL)));
    public static final Supplier<Block> DREADLANDS_GRASS = blocked("dreadlands_grass", () -> SpreadingGrassBlock.dreadlands(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.4F).sound(SoundType.GRASS), DREADLANDS_DIRT));
    public static final Supplier<Block> DREADLANDS_MUCK = blocked("dreadlands_muck", () -> new MuckBlock(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F, 2.5F).sound(SoundType.SLIME_BLOCK)));
    public static final Supplier<Block> CALCIFIED_STONE = blocked("calcified_stone", () -> new Block(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(12.0F, 30.0F).requiresCorrectToolForDrops()));
    public static final Supplier<Block> ABYSSAL_SAND = blocked("abyssal_sand", () -> BlockFactory.sand(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5F).sound(SoundType.SAND), 0x6F845D));
    public static final Supplier<Block> FUSED_ABYSSAL_SAND = blocked("fused_abyssal_sand", () -> new Block(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5F).sound(SoundType.STONE)));

    // Glass
    public static final Supplier<Block> ABYSSAL_SAND_GLASS = blocked("abyssal_sand_glass", () -> BlockFactory.glass(
        BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.GLASS)));

    // Plants (bush: no collision, instant break, needs soil)
    public static final Supplier<Block> LUMINOUS_THISTLE = plant("luminous_thistle", false, 8);
    public static final Supplier<Block> WASTELANDS_THORN = plant("wastelands_thorn", true, 0);

    /** Register a horizontally-facing decorative block plus its item. */
    private static Supplier<Block> facing(String name, MapColor color, float hardness, float resistance, FacingShape shape) {
        return blocked(name, () -> new DecoFacingBlock(
            BlockBehaviour.Properties.of().mapColor(color).strength(hardness, resistance).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion(), shape));
    }

    private static Supplier<Block> metal(String name, MapColor color) {
        return blocked(name, () -> new Block(BlockBehaviour.Properties.of().mapColor(color)
            .strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    }

    /** Register a decorative plant block plus its item. */
    private static Supplier<Block> plant(String name, boolean thorn, int light) {
        return blocked(name, () -> new WastelandPlantBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS)
                .lightLevel(state -> light), thorn));
    }

    /** Register a block and its default {@link BlockItem} under the same id. */
    private static Supplier<Block> blocked(String name, Supplier<Block> factory) {
        Supplier<Block> block = BLOCKS.register(name, factory);
        ChatFormatting color = switch (name) {
            case "block_of_abyssalnite" -> ChatFormatting.DARK_AQUA;
            case "block_of_refined_coralium", "block_of_ethaxium" -> ChatFormatting.AQUA;
            case "block_of_dreadium" -> ChatFormatting.DARK_RED;
            default -> null;
        };
        ITEMS.register(name, () -> color == null
            ? new BlockItem(block.get(), new Item.Properties())
            : new ColoredBlockItem(block.get(), new Item.Properties(), color));
        return block;
    }
}
