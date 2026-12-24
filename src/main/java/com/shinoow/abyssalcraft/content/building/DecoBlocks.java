package com.shinoow.abyssalcraft.content.building;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.ChatFormatting;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.core.block.ColoredBlockItem;

/**
 * Statues, murals, tombstones, metal blocks, Dreadlands ground, abyssal sand and glass, and the plants of the
 * wasteland.
 */
public final class DecoBlocks {

    private DecoBlocks() {}

    /** {@code minecraft:block} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);

    /** {@code minecraft:item} registrar for the block items. */
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    // Decorative deity statues
    public static final Supplier<Block> DECORATIVE_CTHULHU_STATUE = facing("decorative_cthulhu_statue", 6.0F, 12.0F, DecoFacingBlock.ShapeKind.STATUE);
    public static final Supplier<Block> DECORATIVE_HASTUR_STATUE = facing("decorative_hastur_statue", 6.0F, 12.0F, DecoFacingBlock.ShapeKind.STATUE);
    public static final Supplier<Block> DECORATIVE_JZAHAR_STATUE = facing("decorative_jzahar_statue", 6.0F, 12.0F, DecoFacingBlock.ShapeKind.STATUE);
    public static final Supplier<Block> DECORATIVE_AZATHOTH_STATUE = facing("decorative_azathoth_statue", 6.0F, 12.0F, DecoFacingBlock.ShapeKind.STATUE);
    public static final Supplier<Block> DECORATIVE_NYARLATHOTEP_STATUE = facing("decorative_nyarlathotep_statue", 6.0F, 12.0F, DecoFacingBlock.ShapeKind.STATUE);
    public static final Supplier<Block> DECORATIVE_YOG_SOTHOTH_STATUE = facing("decorative_yog_sothoth_statue", 6.0F, 12.0F, DecoFacingBlock.ShapeKind.STATUE);
    public static final Supplier<Block> DECORATIVE_SHUB_NIGGURATH_STATUE = facing("decorative_shub_niggurath_statue", 6.0F, 12.0F, DecoFacingBlock.ShapeKind.STATUE);

    // Mural (facing; 5.0 / 10.0)
    public static final Supplier<Block> MURAL = facing("mural", 5.0F, 10.0F, DecoFacingBlock.ShapeKind.MURAL);

    // Nine ingots each
    public static final Supplier<Block> BLOCK_OF_ABYSSALNITE = metal("block_of_abyssalnite");
    public static final Supplier<Block> BLOCK_OF_REFINED_CORALIUM = metal("block_of_refined_coralium");
    public static final Supplier<Block> BLOCK_OF_DREADIUM = metal("block_of_dreadium");
    public static final Supplier<Block> BLOCK_OF_ETHAXIUM = metal("block_of_ethaxium");

    // Ground blocks
    public static final Supplier<Block> DREADLANDS_DIRT = blocked("dreadlands_dirt", () -> new DreadlandsGroundBlock(
        BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.GRAVEL).randomTicks(), false));
    public static final Supplier<Block> DREADLANDS_GRASS = blocked("dreadlands_grass", () -> new DreadlandsGroundBlock(
        BlockBehaviour.Properties.of().strength(0.4F).sound(SoundType.GRASS).randomTicks(), true));
    public static final Supplier<Block> DREADLANDS_MUCK = blocked("dreadlands_muck", () -> new DreadlandsMuckBlock(
        BlockBehaviour.Properties.of().strength(0.5F, 2.5F).sound(SoundType.SLIME_BLOCK)));
    public static final Supplier<Block> ABYSSAL_SAND = sand("abyssal_sand", SoundType.SAND);
    public static final Supplier<Block> FUSED_ABYSSAL_SAND = sand("fused_abyssal_sand", SoundType.STONE);

    // Glass
    public static final Supplier<Block> ABYSSAL_SAND_GLASS = glass("abyssal_sand_glass");

    // Plants (bush: no collision, instant break, needs soil)
    public static final Supplier<Block> LUMINOUS_THISTLE = plant("luminous_thistle", false, 8);
    public static final Supplier<Block> WASTELANDS_THORN = plant("wastelands_thorn", true, 0);

    /** Register a horizontally-facing decorative block plus its item. */
    private static Supplier<Block> facing(String name, float hardness, float resistance, DecoFacingBlock.ShapeKind shape) {
        return blocked(name, () -> new DecoFacingBlock(
            BlockBehaviour.Properties.of().strength(hardness, resistance).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion(), shape));
    }

    private static Supplier<Block> metal(String name) {
        return blocked(name, () -> new Block(BlockBehaviour.Properties.of()
            .strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    }

    private static Supplier<Block> sand(String name, SoundType sound) {
        return blocked(name, () -> new Block(BlockBehaviour.Properties.of().strength(0.5F).sound(sound)));
    }

    /** Register a non-occluding glass-like block plus its item. */
    private static Supplier<Block> glass(String name) {
        return blocked(name, () -> new Block(
            BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.GLASS).noOcclusion()));
    }

    /** Register a decorative plant block plus its item. */
    private static Supplier<Block> plant(String name, boolean thorn, int light) {
        return blocked(name, () -> new DecoPlantBlock(
            BlockBehaviour.Properties.of().noCollission().instabreak().sound(SoundType.GRASS)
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
