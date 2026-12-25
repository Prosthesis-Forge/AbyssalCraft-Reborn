package com.shinoow.abyssalcraft.platform.client;

import com.shinoow.abyssalcraft.platform.item.SpawnEggCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
*///?}

//? if >=26.4 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}

//? if >=26.1 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
*///?}

/** Colours the models of blocks and items. All colours are {@code 0xRRGGBB}. */
public final class TintCompat {

    /** The colour of a block, outside a world without level and place. */
    @FunctionalInterface
    public interface BlockTint {
        int color(@Nullable BlockGetter level, @Nullable BlockPos pos);
    }

    private record ItemEntry(IntSupplier color, List<Supplier<? extends ItemLike>> items) {}

    private record BlockEntry(int tintIndex, BlockTint tint, List<Supplier<? extends Block>> blocks) {}

    private static final int WHITE = 0xFFFFFF;

    private static final List<ItemEntry> ITEMS = new ArrayList<>();
    private static final List<BlockEntry> BLOCKS = new ArrayList<>();

    private TintCompat() {}

    /** Colours the faces with tint index 0. Spawn eggs have their colours already. */
    @SafeVarargs
    public static void queueItems(IntSupplier color, Supplier<? extends ItemLike>... items) {
        ITEMS.add(new ItemEntry(color, List.of(items)));
    }

    /** Colours the faces with the tint index. */
    @SafeVarargs
    public static void queueBlocks(int tintIndex, BlockTint tint, Supplier<? extends Block>... blocks) {
        BLOCKS.add(new BlockEntry(tintIndex, tint, List.of(blocks)));
    }

    //? if >=26.1 {
    /*public static void attach(IEventBus modBus) {
        //? if >=26.4 {
        modBus.addListener((RegisterEvent event) -> event.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE,
            types -> types.register(ACRef.id("item"), ItemColor.CODEC)));
        //?} else {
        /^modBus.addListener((RegisterColorHandlersEvent.ItemTintSources event) ->
            event.register(ACRef.id("item"), ItemColor.CODEC));
        ^///?}
        modBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) -> {
            for (BlockEntry entry : BLOCKS) {
                List<BlockTintSource> sources = new ArrayList<>(Collections.nCopies(entry.tintIndex(), new BlockColor((level, pos) -> WHITE)));
                sources.add(new BlockColor(entry.tint()));
                event.register(sources, entry.blocks().stream().map(Supplier::get).toArray(Block[]::new));
            }
        });
    }

    private record BlockColor(BlockTint tint) implements BlockTintSource {

        @Override
        public int color(BlockState state) {
            return opaque(tint.color(null, null));
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return opaque(tint.color(level, pos));
        }
    }

    /^* The colour that the mod gives an item. The item definitions ask for it by its type {@code abyssalcraft:item}. ^/
    private record ItemColor(int layer) implements ItemTintSource {

        private static final MapCodec<ItemColor> CODEC = Codec.INT.optionalFieldOf("layer", 0).xmap(ItemColor::new, ItemColor::layer);
        private static final Map<Item, IntSupplier> COLORS = new IdentityHashMap<>();

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity holder) {
            if (COLORS.isEmpty()) {
                ITEMS.forEach(entry -> entry.items().forEach(item -> COLORS.put(item.get().asItem(), entry.color())));
            }
            SpawnEggCompat.Colors egg = SpawnEggCompat.colors(stack.getItem());
            if (egg != null) return opaque(layer == 0 ? egg.background() : egg.spots());
            IntSupplier color = COLORS.get(stack.getItem());
            return opaque(color == null || layer != 0 ? WHITE : color.getAsInt());
        }

        @Override
        public MapCodec<ItemColor> type() {
            return CODEC;
        }
    }
    *///?} else {
    public static void attach(IEventBus modBus) {
        modBus.addListener((RegisterColorHandlersEvent.Item event) -> {
            for (ItemEntry entry : ITEMS) {
                event.register((stack, tintIndex) -> opaque(tintIndex == 0 ? entry.color().getAsInt() : WHITE),
                    entry.items().stream().map(Supplier::get).toArray(ItemLike[]::new));
            }
        });
        modBus.addListener((RegisterColorHandlersEvent.Block event) -> {
            for (BlockEntry entry : BLOCKS) {
                event.register((state, level, pos, tintIndex) ->
                        opaque(tintIndex == entry.tintIndex() ? entry.tint().color(level, pos) : WHITE),
                    entry.blocks().stream().map(Supplier::get).toArray(Block[]::new));
            }
        });
    }
    //?}

    private static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }
}
