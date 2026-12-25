package com.shinoow.abyssalcraft.client.render;

import com.google.common.base.Suppliers;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.EnergyPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.energy.SacrificialAltarBlockEntity;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTableBlock;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTables;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.content.ritual.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.Picture;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Function;
import java.util.function.Supplier;

/** The pedestals and altars show the item that lies on them, and the research table has a feather. */
public final class ACBlockEntityRenderers {

    /** How much higher a flat item floats than a block. */
    private static final float FLAT_ITEM = 0.19F;

    private ACBlockEntityRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        renderers.blockPicture(ResearchTables.RESEARCH_TABLE_BE.get(), feather());
        renderers.blockPicture(RitualBlocks.RITUAL_ALTAR_BE.get(), turning(0.88F, RitualAltarBlockEntity::getCenterItem));
        renderers.blockPicture(RitualBlocks.RITUAL_PEDESTAL_BE.get(),
            turning(0.94F, RitualPedestalBlockEntity::getOffering));
        renderers.blockPicture(EnergyBlocks.ENERGY_PEDESTAL_BE.get(),
            turning(0.94F, EnergyPedestalBlockEntity::getStoredItem));
        renderers.blockPicture(EnergyBlocks.SACRIFICIAL_ALTAR_BE.get(),
            turning(0.88F, SacrificialAltarBlockEntity::getStoredItem));
        renderers.blockPicture(RendingPedestals.RENDING_PEDESTAL_BE.get(), ACBlockEntityRenderers::uprightStaff);
    }

    /** @param height where a block floats above the lower side of the pedestal */
    private static <T extends BlockEntity> Picture<T> turning(float height, Function<T, ItemStack> shown) {
        return (block, partialTick, canvas) -> {
            ItemStack stack = shown.apply(block);
            if (stack.isEmpty()) return;
            canvas.pose().translate(0.5F, stack.getItem() instanceof BlockItem ? height : height + FLAT_ITEM, 0.5F);
            canvas.pose().mulPose(Axis.YP.rotationDegrees(block.getLevel().getGameTime() % 360L + partialTick));
            item(block, stack, canvas);
        };
    }

    private static void uprightStaff(RendingPedestalBlockEntity pedestal, float partialTick, WorldCanvas canvas) {
        ItemStack staff = pedestal.getItem(RendingPedestalBlockEntity.SLOT_STAFF);
        if (staff.isEmpty()) return;
        canvas.pose().translate(0.5F, 1.13F, 0.5F);
        canvas.pose().mulPose(Axis.YP.rotationDegrees(180.0F));
        canvas.pose().mulPose(Axis.ZP.rotationDegrees(45.0F));
        canvas.pose().translate(0.16F, 0.05F, 0.0F);
        item(pedestal, staff, canvas);
    }

    private static Picture<BlockEntity> feather() {
        // Renderers are made before items know their components.
        Supplier<ItemStack> feather = Suppliers.memoize(Items.FEATHER::getDefaultInstance);
        return (table, partialTick, canvas) -> {
            float turned = switch (table.getBlockState().getValue(ResearchTableBlock.FACING)) {
                case EAST -> 45.0F;
                case NORTH -> 135.0F;
                case WEST -> 225.0F;
                default -> 315.0F;
            };
            canvas.pose().translate(0.5F, 1.4F, 0.5F);
            canvas.pose().scale(0.8F, 0.8F, 0.8F);
            canvas.pose().mulPose(Axis.YP.rotationDegrees(turned));
            canvas.pose().mulPose(Axis.ZP.rotationDegrees(45.0F));
            canvas.pose().translate(-0.32F, -0.5F, -0.45F);
            item(table, feather.get(), canvas);
        };
    }

    private static void item(BlockEntity block, ItemStack stack, WorldCanvas canvas) {
        canvas.item(stack, ItemDisplayContext.GROUND, canvas.light(), null, block.getLevel(), 0);
    }
}
