package com.shinoow.abyssalcraft.content.material;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;

/** The ores. */
public final class OreBlocks {

    private OreBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    /** Every ore block, in registration order (available for datagen / other consumers). */
    public static final List<Supplier<Block>> ALL = new ArrayList<>();

    /** Register an ore block + its {@link BlockItem}. {@code requiresCorrectToolForDrops} + legacy strength. */
    private static Supplier<Block> ore(String name, float hardness, float resistance) {
        Supplier<Block> block = BLOCKS.register(name, () ->
            new Block(BlockBehaviour.Properties.of().strength(hardness, resistance).requiresCorrectToolForDrops()));
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        ALL.add(block);
        return block;
    }

    public static final Supplier<Block> CORALIUM_ORE = ore("coralium_ore", 3.0F, 6.0F);
    public static final Supplier<Block> ABYSSALNITE_ORE = ore("abyssalnite_ore", 3.0F, 6.0F);
    public static final Supplier<Block> ABYSSAL_ABYSSALNITE_ORE = ore("abyssal_abyssalnite_ore", 3.0F, 6.0F);
    public static final Supplier<Block> DREADLANDS_ABYSSALNITE_ORE = ore("dreadlands_abyssalnite_ore", 2.5F, 20.0F);
    public static final Supplier<Block> DREADED_ABYSSALNITE_ORE = ore("dreaded_abyssalnite_ore", 2.5F, 20.0F);
    public static final Supplier<Block> NITRE_ORE = ore("nitre_ore", 3.0F, 6.0F);
    public static final Supplier<Block> ABYSSAL_CORALIUM_ORE = ore("abyssal_coralium_ore", 3.0F, 6.0F);
    public static final Supplier<Block> ABYSSAL_IRON_ORE = ore("abyssal_iron_ore", 3.0F, 6.0F);
    public static final Supplier<Block> ABYSSAL_GOLD_ORE = ore("abyssal_gold_ore", 5.0F, 10.0F);
    public static final Supplier<Block> ABYSSAL_DIAMOND_ORE = ore("abyssal_diamond_ore", 5.0F, 10.0F);
    public static final Supplier<Block> ABYSSAL_NITRE_ORE = ore("abyssal_nitre_ore", 3.0F, 6.0F);
    public static final Supplier<Block> PEARLESCENT_CORALIUM_ORE = ore("pearlescent_coralium_ore", 8.0F, 10.0F);
    public static final Supplier<Block> LIQUIFIED_CORALIUM_ORE = ore("liquified_coralium_ore", 10.0F, 12.0F);
}
