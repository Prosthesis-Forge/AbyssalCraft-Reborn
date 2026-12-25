package com.shinoow.abyssalcraft.content.creature.block;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** Blocks that host the Shoggoth ooze, biomass and monolith-building behavior. */
public final class ShoggothBlocks {

    private ShoggothBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final TagKey<Block> WORSHIP_TARGETS =
        TagKey.create(Registries.BLOCK, ACRef.id("shoggoth_worship_targets"));

    public static final Supplier<ShoggothOozeBlock> SHOGGOTH_OOZE = BLOCKS.register("shoggoth_ooze", () ->
        new ShoggothOozeBlock(BlockFactory.properties().mapColor(MapColor.COLOR_GREEN).strength(1.0F).sound(SoundType.SLIME_BLOCK)
            .randomTicks().noOcclusion()));
    public static final Supplier<ShoggothBiomassBlock> SHOGGOTH_BIOMASS = BLOCKS.register("shoggoth_biomass", () ->
        new ShoggothBiomassBlock(BlockFactory.properties().mapColor(MapColor.COLOR_GREEN).strength(1.0F, 18.0F).sound(SoundType.SAND)
            .lightLevel(state -> 8).noOcclusion()));
    public static final Supplier<BlockEntityType<ShoggothBiomassBlockEntity>> SHOGGOTH_BIOMASS_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "shoggoth_biomass",
            ShoggothBiomassBlockEntity::new, SHOGGOTH_BIOMASS);

    static {
        ITEMS.register("shoggoth_ooze", () -> new BlockItem(SHOGGOTH_OOZE.get(), ItemCompat.properties()));
    }
}
