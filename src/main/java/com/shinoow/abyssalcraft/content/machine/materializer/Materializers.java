package com.shinoow.abyssalcraft.content.machine.materializer;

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

/** Block, block entity, menu and recipes of the materializer. */
public final class Materializers {

    private Materializers() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES = ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    public static final Supplier<Block> MATERIALIZER = BLOCKS.register("materializer", () ->
        new MaterializerBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(2.5F, 12.0F).requiresCorrectToolForDrops()));

    public static final Supplier<BlockItem> MATERIALIZER_ITEM = ITEMS.register("materializer", () ->
        new BlockItem(MATERIALIZER.get(), ItemCompat.properties()));

    public static final Supplier<BlockEntityType<MaterializerBlockEntity>> MATERIALIZER_BE = BlockEntityCompat.register(BLOCK_ENTITIES, "materializer",
            MaterializerBlockEntity::new, MATERIALIZER);

    public static final Supplier<MenuType<MaterializerMenu>> MATERIALIZER_MENU = MENUS.register("materializer", () ->
        MenuCompat.create(MaterializerMenu::new));

}
