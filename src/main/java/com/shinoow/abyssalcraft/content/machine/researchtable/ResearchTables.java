package com.shinoow.abyssalcraft.content.machine.researchtable;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** Block, block entity and menu of the research table. */
public final class ResearchTables {

    private ResearchTables() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES = ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    public static final Supplier<Block> RESEARCH_TABLE = BLOCKS.register("research_table", () ->
        new ResearchTableBlock(BlockFactory.properties().mapColor(MapColor.COLOR_BROWN).strength(2.0F, 5.0F).sound(SoundType.WOOD)
            .lightLevel(state -> 6).noOcclusion()));

    public static final Supplier<BlockItem> RESEARCH_TABLE_ITEM = ITEMS.register("research_table", () ->
        new BlockItem(RESEARCH_TABLE.get(), ItemCompat.properties()));

    public static final Supplier<BlockEntityType<ResearchTableBlockEntity>> RESEARCH_TABLE_BE = BlockEntityCompat.register(BLOCK_ENTITIES, "research_table",
            ResearchTableBlockEntity::new, RESEARCH_TABLE);

    public static final Supplier<MenuType<ResearchTableMenu>> RESEARCH_TABLE_MENU = MENUS.register("research_table", () ->
        MenuCompat.create((windowId, inventory, data) ->
            new ResearchTableMenu(ResearchTables.RESEARCH_TABLE_MENU.get(), windowId, inventory)));
}
