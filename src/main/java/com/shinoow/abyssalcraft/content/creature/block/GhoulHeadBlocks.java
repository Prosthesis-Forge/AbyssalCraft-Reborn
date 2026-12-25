package com.shinoow.abyssalcraft.content.creature.block;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

import java.util.List;
import java.util.function.Supplier;

/** The heads that the four kinds of depths ghouls drop. */
public final class GhoulHeadBlocks {

    private GhoulHeadBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    public static final Supplier<Block> DEPTHS_GHOUL_HEAD = register("dghead");
    public static final Supplier<Block> PETE_HEAD = register("phead");
    public static final Supplier<Block> WILSON_HEAD = register("whead");
    public static final Supplier<Block> ORANGE_HEAD = register("ohead");

    public static final List<Supplier<Block>> ALL = List.of(
        DEPTHS_GHOUL_HEAD, PETE_HEAD, WILSON_HEAD, ORANGE_HEAD);

    private static Supplier<Block> register(String id) {
        Supplier<Block> block = BLOCKS.register(id, () -> new GhoulHeadBlock(
            BlockFactory.properties().mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).noOcclusion()));
        ITEMS.register(id, () -> new BlockItem(block.get(), ItemCompat.properties()));
        return block;
    }
}
