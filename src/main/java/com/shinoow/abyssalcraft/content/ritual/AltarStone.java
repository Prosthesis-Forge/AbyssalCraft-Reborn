package com.shinoow.abyssalcraft.content.ritual;

import java.util.Locale;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;

/** The stones that ritual altars and pedestals are made of, each with the book that it takes to shape it. */
public enum AltarStone implements StringRepresentable {

    COBBLESTONE(0, () -> Blocks.COBBLESTONE),
    DARKSTONE_COBBLESTONE(0, BaseBlocks.DARKSTONE_COBBLESTONE),
    ABYSSAL_COBBLESTONE(1, BaseBlocks.ABYSSAL_COBBLESTONE),
    CORALIUM_COBBLESTONE(1, BaseBlocks.CORALIUM_COBBLESTONE),
    DREADSTONE_COBBLESTONE(2, BaseBlocks.DREADSTONE_COBBLESTONE),
    ELYSIAN_COBBLESTONE(2, BaseBlocks.ELYSIAN_COBBLESTONE),
    ETHAXIUM_BRICKS(3, BaseBlocks.ETHAXIUM_BRICKS),
    DARK_ETHAXIUM_BRICK(3, BaseBlocks.DARK_ETHAXIUM_BRICK);

    public static final EnumProperty<AltarStone> PROPERTY = EnumProperty.create("stone", AltarStone.class);

    private final int bookType;
    private final Supplier<Block> block;

    AltarStone(int bookType, Supplier<Block> block) {
        this.bookType = bookType;
        this.block = block;
    }

    /** The stone of a block, or of an altar or a pedestal; {@code null} if no altar is made of it. */
    @Nullable
    public static AltarStone of(BlockState state) {
        if (state.hasProperty(PROPERTY)) return state.getValue(PROPERTY);
        for (AltarStone stone : values()) {
            if (state.is(stone.block.get())) return stone;
        }
        return null;
    }

    public int bookType() {
        return bookType;
    }

    public Block block() {
        return block.get();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
