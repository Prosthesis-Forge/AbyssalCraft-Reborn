package com.shinoow.abyssalcraft.content.material;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;

/** The ores. */
public final class OreBlocks {

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    private static final List<Ore> ORES = new ArrayList<>();

    public static final Supplier<Block> CORALIUM_ORE = ore("coralium_ore", MapColor.STONE, 3.0F, 6.0F, 2, "coralium", Drop.CORALIUM);
    public static final Supplier<Block> ABYSSALNITE_ORE = ore("abyssalnite_ore", MapColor.STONE, 3.0F, 6.0F, 2, "abyssalnite", null);

    static {
        ore("nitre_ore", MapColor.STONE, 3.0F, 6.0F, 2, "saltpeter", Drop.NITRE);
        ore("abyssal_abyssalnite_ore", MapColor.COLOR_GREEN, 3.0F, 6.0F, 2, "abyssalnite", null);
        ore("abyssal_iron_ore", MapColor.COLOR_GREEN, 3.0F, 6.0F, 2, "iron", null);
        ore("abyssal_copper_ore", MapColor.COLOR_GREEN, 3.0F, 6.0F, 2, "copper", null);
        ore("abyssal_tin_ore", MapColor.COLOR_GREEN, 3.0F, 6.0F, 2, "tin", null);
        ore("abyssal_nitre_ore", MapColor.COLOR_GREEN, 3.0F, 6.0F, 2, "saltpeter", Drop.NITRE);
        ore("abyssal_gold_ore", MapColor.COLOR_GREEN, 5.0F, 10.0F, 2, "gold", null);
        ore("abyssal_diamond_ore", MapColor.COLOR_GREEN, 5.0F, 10.0F, 2, "diamond", Drop.DIAMOND);
        ore("abyssal_coralium_ore", MapColor.COLOR_GREEN, 3.0F, 6.0F, 3, "coralium", Drop.CORALIUM);
        ore("dreadlands_abyssalnite_ore", MapColor.COLOR_RED, 2.5F, 20.0F, 4, "abyssalnite", null);
        ore("dreaded_abyssalnite_ore", MapColor.COLOR_RED, 2.5F, 20.0F, 4, null, null);
        ore("liquified_coralium_ore", MapColor.COLOR_GREEN, 10.0F, 12.0F, 4, null, null);
        ore("pearlescent_coralium_ore", MapColor.COLOR_GREEN, 8.0F, 10.0F, 5, null, Drop.PEARL);
    }

    private OreBlocks() {}

    /** What an ore drops: 1 to {@code most} of an item, and experience. */
    public enum Drop {
        CORALIUM("coralium_gem", 3, 0, 2),
        NITRE("nitre", 3, 0, 2),
        DIAMOND("minecraft:diamond", 1, 3, 7),
        PEARL("coralium_pearl", 2, 2, 5);

        private final String item;
        private final int most;
        private final UniformInt experience;

        Drop(String item, int most, int leastExperience, int mostExperience) {
            this.item = item;
            this.most = most;
            this.experience = UniformInt.of(leastExperience, mostExperience);
        }

        public String item() {
            return item;
        }

        public int most() {
            return most;
        }
    }

    /**
     * An ore. {@code toolLevel} is the level of the pickaxe that it takes, {@code material} its name in the tags that
     * mods share, or {@code null}. Without a {@code drop} it drops itself.
     */
    public record Ore(String id, int toolLevel, String material, Drop drop) {}

    public static List<Ore> all() {
        return Collections.unmodifiableList(ORES);
    }

    private static Supplier<Block> ore(String id, MapColor color, float hardness, float resistance, int toolLevel,
                                       String material, Drop drop) {
        ORES.add(new Ore(id, toolLevel, material, drop));
        Supplier<Block> block = BLOCKS.register(id, () -> {
            var properties = BlockBehaviour.Properties.of().mapColor(color).strength(hardness, resistance).requiresCorrectToolForDrops();
            return drop == null ? new Block(properties) : BlockFactory.experienceBlock(properties, drop.experience);
        });
        ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
