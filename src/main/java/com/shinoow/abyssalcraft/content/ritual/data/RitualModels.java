package com.shinoow.abyssalcraft.content.ritual.data;

import net.minecraft.world.level.block.Block;

import com.shinoow.abyssalcraft.content.ritual.AltarStone;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.core.datagen.BlockModels;

/** The models of the ritual altar and the pedestal, which look like the stone that they are made of. */
public final class RitualModels {

    private RitualModels() {}

    public static void write(BlockModels models) {
        inEveryStone(models, RitualBlocks.RITUAL_ALTAR.get());
        inEveryStone(models, RitualBlocks.RITUAL_PEDESTAL.get());
    }

    private static void inEveryStone(BlockModels models, Block block) {
        String shape = BlockModels.name(block);
        models.byValue(block, AltarStone.PROPERTY, stone ->
            models.model(shape + "_" + stone.getSerializedName(), shape, "stone", texture(stone)));
    }

    private static String texture(AltarStone stone) {
        return switch (stone) {
            case COBBLESTONE -> "minecraft:block/cobblestone";
            case ETHAXIUM_BRICKS -> "ethaxium_bricks/bricks_base";
            case DARK_ETHAXIUM_BRICK -> "ethaxium_bricks/dark_bricks_base";
            default -> stone.getSerializedName();
        };
    }
}
