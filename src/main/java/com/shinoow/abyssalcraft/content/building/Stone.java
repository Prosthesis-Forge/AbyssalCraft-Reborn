package com.shinoow.abyssalcraft.content.building;

import com.shinoow.abyssalcraft.platform.block.BlockFactory;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The stones. Bricks, slabs, stairs, fences and pillars are as hard as the stone that they are made of. */
public enum Stone {

    DARKSTONE(1.65F, 12.0F, 2.2F, 0, MapColor.COLOR_BLACK),
    ABYSSAL(1.8F, 12.0F, 2.6F, 2, MapColor.COLOR_GREEN),
    DREADSTONE(2.5F, 20.0F, 3.3F, 4, MapColor.COLOR_RED),
    ELYSIAN(2.5F, 20.0F, 3.3F, 4, MapColor.COLOR_LIGHT_BLUE),
    CORALIUM(1.5F, 10.0F, 2.0F, 0, MapColor.COLOR_CYAN),
    ETHAXIUM(100.0F, Stone.BLAST_PROOF, 0.0F, 8, MapColor.SNOW),
    DARK_ETHAXIUM(150.0F, Stone.BLAST_PROOF, 0.0F, 8, MapColor.COLOR_GRAY),
    OMOTHOL(10.0F, 12.0F, 0.0F, 6, MapColor.COLOR_BLACK),
    MONOLITH(6.0F, 24.0F, 0.0F, 0, MapColor.COLOR_BLACK);

    private static final float BLAST_PROOF = 3600000.0F;

    private final float hardness;
    private final float resistance;
    private final float cobblestoneHardness;
    private final int toolLevel;
    private final MapColor color;
    private final List<String> blocks = new ArrayList<>();

    Stone(float hardness, float resistance, float cobblestoneHardness, int toolLevel, MapColor color) {
        this.hardness = hardness;
        this.resistance = resistance;
        this.cobblestoneHardness = cobblestoneHardness;
        this.toolLevel = toolLevel;
        this.color = color;
    }

    /** The level of the pickaxe that the stone takes. */
    public int toolLevel() {
        return toolLevel;
    }

    /** The ids of the blocks made of this stone. */
    public List<String> blocks() {
        return Collections.unmodifiableList(blocks);
    }

    /** Counts the block {@code id} to this stone. */
    void add(String id) {
        blocks.add(id);
    }

    BlockBehaviour.Properties properties() {
        return properties(hardness);
    }

    BlockBehaviour.Properties cobblestone() {
        return properties(cobblestoneHardness);
    }

    private BlockBehaviour.Properties properties(float strength) {
        return BlockFactory.properties().mapColor(color).strength(strength, resistance).requiresCorrectToolForDrops();
    }
}
