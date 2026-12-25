package com.shinoow.abyssalcraft.content.material;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

/** The elements and their crystals, in four sizes. All share grey textures that are tinted for each element. */
public final class Crystals {

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    /** Every element, in the order of the colours in {@code clientvars.json}. */
    public static final List<Element> ELEMENTS = Stream.of(
        "iron", "gold", "sulfur", "carbon", "oxygen", "hydrogen", "nitrogen", "phosphorus", "potassium", "nitrate",
        "methane", "redstone", "abyssalnite", "coralium", "dreadium", "blaze", "silicon", "magnesium", "aluminium",
        "silica", "alumina", "magnesia", "zinc", "calcium", "beryllium", "beryl", "copper", "tin")
        .map(Element::new).toList();

    private Crystals() {}

    /** One element: nine of a size make one of the next, from fragment to shard to crystal to cluster. */
    public static final class Element {

        private final String name;
        private final Supplier<Item> fragment;
        private final Supplier<Item> shard;
        private final Supplier<Item> crystal;
        private final Supplier<Block> cluster;

        private Element(String name) {
            this.name = name;
            this.crystal = item("crystal_" + name);
            this.shard = item("crystal_shard_" + name);
            this.fragment = item("crystal_fragment_" + name);
            this.cluster = BLOCKS.register(name + "_crystal_cluster", () -> new CrystalClusterBlock(
                BlockFactory.properties().strength(4.0F, 8.0F).sound(SoundType.GLASS)
                    .requiresCorrectToolForDrops().noOcclusion()));
            ITEMS.register(name + "_crystal_cluster", () -> new BlockItem(cluster.get(), ItemCompat.properties()));
        }

        private static Supplier<Item> item(String id) {
            return ITEMS.register(id, () -> new Item(ItemCompat.properties()));
        }

        public String name() {
            return name;
        }

        public Supplier<Item> fragment() {
            return fragment;
        }

        public Supplier<Item> shard() {
            return shard;
        }

        public Supplier<Item> crystal() {
            return crystal;
        }

        public Supplier<Block> cluster() {
            return cluster;
        }
    }

    public static Element element(String name) {
        return ELEMENTS.stream().filter(element -> element.name.equals(name)).findFirst().orElseThrow();
    }

    /** Whether a Crystal Bag takes the stack: a crystal, a shard or a fragment. */
    public static boolean isLoose(ItemStack stack) {
        Item item = stack.getItem();
        return ELEMENTS.stream().anyMatch(element -> item == element.crystal.get() || item == element.shard.get()
            || item == element.fragment.get());
    }
}
