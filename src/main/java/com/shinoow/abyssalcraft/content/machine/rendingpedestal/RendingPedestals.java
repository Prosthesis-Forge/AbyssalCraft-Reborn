package com.shinoow.abyssalcraft.content.machine.rendingpedestal;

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

public final class RendingPedestals {

    private RendingPedestals() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    public static final Supplier<Block> RENDING_PEDESTAL = BLOCKS.register("rending_pedestal", () ->
        new RendingPedestalBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(6.0F, 12.0F).requiresCorrectToolForDrops()
            .sound(SoundType.STONE).noOcclusion()));
    public static final Supplier<Item> RENDING_PEDESTAL_ITEM =
        ITEMS.register("rending_pedestal", () ->
            new BlockItem(RENDING_PEDESTAL.get(), ItemCompat.properties()));
    public static final Supplier<BlockEntityType<RendingPedestalBlockEntity>> RENDING_PEDESTAL_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "rending_pedestal",
            RendingPedestalBlockEntity::new, RENDING_PEDESTAL);
    public static final Supplier<MenuType<RendingPedestalMenu>> RENDING_PEDESTAL_MENU =
        MENUS.register("rending_pedestal", () -> MenuCompat.create((window, inventory, data) -> new RendingPedestalMenu(window, inventory)));
}
