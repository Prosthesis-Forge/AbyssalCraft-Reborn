package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.knowledge.NecronomiconActions;
import com.shinoow.abyssalcraft.content.ritual.AltarStone;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarFormation;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.content.ritual.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Real-level regression for the Necronomicon create-altar action. */
public final class RitualAltarFormationFixture {

    private RitualAltarFormationFixture() {}

    public static void run(MinecraftServer server) {
        BlockState cobblestone = Blocks.COBBLESTONE.defaultBlockState();
        run(server.overworld(), cobblestone, 0, "cobblestone", 520, false);
        run(server.overworld(), cobblestone, 0, "cross_chunk_cobblestone", 527, false);
        run(server.overworld(), cobblestone, 0, "obstructed_cobblestone", 536, true);
        run(server.getLevel(ACDimensions.ABYSSAL_WASTELAND), BaseBlocks.ABYSSAL_COBBLESTONE.get().defaultBlockState(), 1,
            "abyssal_cobblestone", 520, false);
        run(server.getLevel(ACDimensions.DREADLANDS), BaseBlocks.DREADSTONE_COBBLESTONE.get().defaultBlockState(), 2,
            "dreadstone_cobblestone", 520, false);
        run(server.getLevel(ACDimensions.OMOTHOL), BaseBlocks.ETHAXIUM_BRICKS.get().defaultBlockState(), 3,
            "ethaxium_bricks", 520, false);
        run(server.getLevel(ACDimensions.DARK_REALM), cobblestone, 4, "dark_realm_cobblestone", 520, false);
    }

    private static void run(ServerLevel level, BlockState material,
                            int bookType, String label, int coordinate, boolean obstructed) {
        int y = LevelCompat.top(level) - 2;
        BlockPos center = new BlockPos(coordinate, y, coordinate);
        BlockPos obstruction = center.offset(RitualAltarFormation.PEDESTAL_OFFSETS.get(0)).east();
        level.setBlockAndUpdate(center, material);
        for (BlockPos offset : RitualAltarFormation.PEDESTAL_OFFSETS) {
            level.setBlockAndUpdate(center.offset(offset), material);
        }
        if (obstructed) level.setBlockAndUpdate(obstruction, Blocks.OBSIDIAN.defaultBlockState());
        try {
            require(RitualAltarFormation.canCreate(level, center, bookType),
                "Necronomicon did not recognize the " + label + " ring in " + ACRef.of(level.dimension()));
            require(RitualAltarFormation.canCreate(level, center, 4),
                "Abyssalnomicon did not recognize the lower-tier " + label + " ring");
            require(NecronomiconActions.execute(null, level, center, bookType, InteractionHand.MAIN_HAND)
                .consumesAction(), "Necronomicon action registry did not create the " + label + " altar");
            require(level.getBlockState(center).is(RitualBlocks.RITUAL_ALTAR.get())
                && level.getBlockEntity(center) instanceof RitualAltarBlockEntity,
                "center did not become a functional ritual altar");
            for (BlockPos offset : RitualAltarFormation.PEDESTAL_OFFSETS) {
                BlockPos pedestal = center.offset(offset);
                require(level.getBlockState(pedestal).is(RitualBlocks.RITUAL_PEDESTAL.get())
                    && level.getBlockEntity(pedestal) instanceof RitualPedestalBlockEntity,
                    "ring block did not become a functional ritual pedestal at " + offset);
                require(level.getBlockState(pedestal).getValue(AltarStone.PROPERTY).block() == material.getBlock(),
                    "the pedestal forgot its stone at " + offset);
            }
            require(!obstructed || level.getBlockState(obstruction).is(Blocks.OBSIDIAN),
                "altar formation replaced a block outside the nine designated points");
            require(Block.getDrops(level.getBlockState(center), level, center, level.getBlockEntity(center), null, ItemStack.EMPTY).stream()
                .allMatch(drop -> drop.is(material.getBlock().asItem())), "the altar does not drop its stone");
            System.out.printf("RR_RITUAL_ALTAR_FORMATION_OK dimension=%s material=%s pedestals=8 book=%d%n",
                ACRef.of(level.dimension()), label, bookType);
        } finally {
            level.setBlockAndUpdate(center, Blocks.AIR.defaultBlockState());
            for (BlockPos offset : RitualAltarFormation.PEDESTAL_OFFSETS) {
                level.setBlockAndUpdate(center.offset(offset), Blocks.AIR.defaultBlockState());
            }
            if (obstructed) level.setBlockAndUpdate(obstruction, Blocks.AIR.defaultBlockState());
        }
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("RR_RITUAL_ALTAR_FORMATION_FAIL " + reason);
    }
}
