package com.shinoow.abyssalcraft.content.ritual;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.block.ColoredBlockItem;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** The ritual altars and pedestals. */
public final class RitualBlocks {

    private RitualBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);

    public static final Supplier<Block> RITUAL_ALTAR = BLOCKS.register("ritual_altar", () ->
        new RitualAltarBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(4.0F, 300.0F).requiresCorrectToolForDrops().noOcclusion()));

    public static final Supplier<BlockItem> RITUAL_ALTAR_ITEM = ITEMS.register("ritual_altar", () ->
        new BlockItem(RITUAL_ALTAR.get(), ItemCompat.properties()));

    public static final Supplier<BlockEntityType<RitualAltarBlockEntity>> RITUAL_ALTAR_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "ritual_altar",
            RitualAltarBlockEntity::new, RITUAL_ALTAR);

    public static final Supplier<Block> RITUAL_PEDESTAL = BLOCKS.register("ritual_pedestal", () ->
        new RitualPedestalBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(4.0F, 300.0F).requiresCorrectToolForDrops().noOcclusion()));

    public static final Supplier<BlockItem> RITUAL_PEDESTAL_ITEM = ITEMS.register("ritual_pedestal", () ->
        new BlockItem(RITUAL_PEDESTAL.get(), ItemCompat.properties()));

    public static final Supplier<BlockEntityType<RitualPedestalBlockEntity>> RITUAL_PEDESTAL_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "ritual_pedestal",
            RitualPedestalBlockEntity::new, RITUAL_PEDESTAL);

    public static final Supplier<Block> CORALIUM_INFUSED_STONE = block("coralium_infused_stone", () ->
        BlockFactory.experienceBlock(BlockFactory.properties().mapColor(MapColor.STONE)
            .strength(3.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final Supplier<Block> DREADLANDS_INFUSED_POWERSTONE = block("dreadlands_infused_powerstone", () ->
        new DreadlandsPowerstoneBlock(BlockFactory.properties().mapColor(MapColor.COLOR_RED)
            .strength(50.0F, 3000.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion()));

    public static final Supplier<Block> ODB_CORE = block("odb_core", () ->
        new OblivionDeathbombCoreBlock(BlockFactory.properties().mapColor(MapColor.COLOR_PURPLE)
            .strength(3.0F, 0.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()),
        ChatFormatting.DARK_RED);

    public static final Supplier<Block> OBLIVION_DEATHBOMB = block("oblivion_deathbomb", () ->
        new TntBlock(BlockFactory.properties().mapColor(MapColor.COLOR_PURPLE)
            .strength(3.0F, 0.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()),
        ChatFormatting.DARK_RED);

    private static Supplier<Block> block(String id, Supplier<? extends Block> factory) {
        return block(id, factory, null);
    }

    private static Supplier<Block> block(String id, Supplier<? extends Block> factory, ChatFormatting color) {
        Supplier<Block> block = BLOCKS.register(id, factory);
        ITEMS.register(id, () -> color == null
            ? new BlockItem(block.get(), ItemCompat.properties())
            : new ColoredBlockItem(block.get(), ItemCompat.properties(), color));
        return block;
    }
}
