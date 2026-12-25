package com.shinoow.abyssalcraft.content.machine.brewing;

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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** Block, block entity and menu of the sequential brewing stand. */
public final class BrewingStands {

    private BrewingStands() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES = ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    public static final Supplier<Block> BREWING_STAND = BLOCKS.register("sequential_brewing_stand", () ->
        new BrewingStandBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(0.5F).requiresCorrectToolForDrops().noOcclusion()));

    public static final Supplier<BlockItem> BREWING_STAND_ITEM = ITEMS.register("sequential_brewing_stand", () ->
        new BlockItem(BREWING_STAND.get(), ItemCompat.properties()));

    public static final Supplier<BlockEntityType<BrewingStandBlockEntity>> BREWING_STAND_BE = BlockEntityCompat.register(BLOCK_ENTITIES, "sequential_brewing_stand",
            BrewingStandBlockEntity::new, BREWING_STAND);

    public static final Supplier<MenuType<BrewingStandMenu>> BREWING_STAND_MENU = MENUS.register("sequential_brewing_stand", () ->
        MenuCompat.create((windowId, inventory, data) -> new BrewingStandMenu(windowId, inventory)));
}
