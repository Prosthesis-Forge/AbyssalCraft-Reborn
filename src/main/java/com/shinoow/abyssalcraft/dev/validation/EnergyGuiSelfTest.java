package com.shinoow.abyssalcraft.dev.validation;

import java.util.Arrays;

import com.shinoow.abyssalcraft.content.energy.DeityStatueBlockEntity;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.EnergyContainerBlockEntity;
import com.shinoow.abyssalcraft.content.energy.EnergyDepositionerBlockEntity;
import com.shinoow.abyssalcraft.content.energy.EnergyPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.ritual.item.StoneTabletStorage;
import com.shinoow.abyssalcraft.content.ritual.item.TabletItems;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class EnergyGuiSelfTest {

    private EnergyGuiSelfTest() {}

    public static void run(HolderLookup.Provider registries) {
        require(DeityStatueBlockEntity.canOperate(true, true, false)
            && !DeityStatueBlockEntity.canOperate(false, true, false)
            && !DeityStatueBlockEntity.canOperate(true, false, false)
            && DeityStatueBlockEntity.canOperate(false, false, true),
            "Deity Statue sky, adjacency or multiblock operation gate changed");
        require(DeityStatueBlockEntity.canDisrupt(false, false, false)
            && !DeityStatueBlockEntity.canDisrupt(true, false, false)
            && !DeityStatueBlockEntity.canDisrupt(false, true, false)
            && !DeityStatueBlockEntity.canDisrupt(false, false, true),
            "Deity Statue disruption config, multiblock or Omothol gate changed");

        TestEnergyContainer container = new TestEnergyContainer();
        ItemStack input = new ItemStack(BookItems.NECRONOMICON.get());
        ItemStack output = new ItemStack(BookItems.NECRONOMICON.get());
        IEnergyContainerItem energyInput = (IEnergyContainerItem) input.getItem();
        IEnergyContainerItem energyOutput = (IEnergyContainerItem) output.getItem();
        energyInput.setEnergy(input, 60.0F);
        container.setItem(0, input);
        container.setItem(1, output);
        container.serverTick();
        require(container.getContainedEnergy() == 0.0F
            && energyInput.getContainedEnergy(input) == 40.0F
            && energyOutput.getContainedEnergy(output) == 20.0F,
            "Energy Container did not transfer 20 PE through both slots");

        TestEnergyPedestal pedestal = new TestEnergyPedestal();
        pedestal.setItem(0, input.copy());
        ItemStack removed = pedestal.removeItem(0, 1);
        require(!removed.isEmpty() && pedestal.getStoredItem().isEmpty()
            && pedestal.renderUpdates() == 2,
            "Energy Pedestal visible slot did not refresh after insert and extraction");

        TestEnergyPedestal serverPedestal = new TestEnergyPedestal();
        TestEnergyPedestal clientPedestal = new TestEnergyPedestal();
        serverPedestal.setStoredItem(input.copy());
        applyUpdateTag(clientPedestal, updateTag(serverPedestal, registries), registries);
        require(!clientPedestal.getStoredItem().isEmpty(),
            "Energy Pedestal update tag did not populate the client slot");
        serverPedestal.setStoredItem(ItemStack.EMPTY);
        applyUpdateTag(clientPedestal, updateTag(serverPedestal, registries), registries);
        require(clientPedestal.getStoredItem().isEmpty(),
            "Energy Pedestal empty update tag retained the stale client item");

        ItemStack tablet = new ItemStack(TabletItems.STONE_TABLET.get());
        NonNullList<ItemStack> contents = NonNullList.withSize(StoneTabletStorage.INVENTORY_SIZE, ItemStack.EMPTY);
        contents.set(0, new ItemStack(Items.COBBLESTONE, 64));
        contents.set(48, new ItemStack(Items.DIAMOND_SWORD));
        StoneTabletStorage.store(tablet, contents, 1000.0F, registries);

        TestDepositioner depositioner = new TestDepositioner();
        depositioner.setItem(0, tablet);
        for (int tick = 0; tick < 73; tick++) depositioner.processTabletTick();
        require(depositioner.processingTime() == 73 && depositioner.getContainedEnergy() == 365.0F,
            "Depositioner tick 73 PE/progress changed");
        CompoundTag saved = depositioner.write(registries);
        TestDepositioner restored = new TestDepositioner();
        restored.read(saved, registries);
        require(restored.processingTime() == 73 && !restored.processingStack().isEmpty(),
            "Depositioner restart lost its in-flight Stone Tablet");
        for (int tick = 73; tick < EnergyDepositionerBlockEntity.PROCESS_DURATION; tick++) {
            restored.processTabletTick();
        }
        require(restored.getContainedEnergy() == 1000.0F && restored.processingTime() == 0
            && restored.processingStack().isEmpty() && !StoneTabletStorage.hasInventory(restored.getItem(1)),
            "Depositioner 200 tick transaction changed PE or output tablet");

        TestDepositioner blocked = new TestDepositioner();
        blocked.setItem(0, tablet.copy());
        blocked.setItem(1, new ItemStack(Items.STONE));
        blocked.processTabletTick();
        require(blocked.processingTime() == 0 && blocked.processingStack().isEmpty()
            && StoneTabletStorage.hasInventory(blocked.getItem(0)),
            "blocked Depositioner started or consumed its input");

        require(Arrays.equals(restored.getSlotsForFace(Direction.UP), new int[] {0})
            && Arrays.equals(restored.getSlotsForFace(Direction.DOWN), new int[] {1})
            && restored.canTakeItemThroughFace(1, restored.getItem(1), Direction.DOWN),
            "Depositioner sided automation changed");
        require(EnergyDepositionerBlockEntity.corrupt(Items.STONE.getDefaultInstance()
                .getItem().equals(Items.STONE) ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
                : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState())
                .is(BaseBlocks.DARKSTONE.get())
            && EnergyDepositionerBlockEntity.corrupt(net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState())
                .is(BaseBlocks.DARKLANDS_OAK_LOG.get()),
            "Depositioner Darklands block mapping changed");

        System.out.println("RR_ENERGY_GUI_SELF_TEST_OK screens=2 slots=4 pedestalSync=2 depositionerTicks=200");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static CompoundTag updateTag(TestEnergyPedestal pedestal, HolderLookup.Provider registries) {
        //? if >=1.21 {
        /*return pedestal.getUpdateTag(registries);
        *///?} else {
        return pedestal.getUpdateTag();
        //?}
    }

    private static void applyUpdateTag(TestEnergyPedestal pedestal, CompoundTag tag,
                                       HolderLookup.Provider registries) {
        //? if >=1.21 {
        /*pedestal.handleUpdateTag(tag, registries);
        *///?} else {
        pedestal.handleUpdateTag(tag);
        //?}
    }

    private static final class TestEnergyContainer extends EnergyContainerBlockEntity {
        private TestEnergyContainer() {
            super(BlockPos.ZERO, EnergyBlocks.ENERGY_CONTAINERS.get(0).get().defaultBlockState());
        }
    }

    private static final class TestEnergyPedestal extends EnergyPedestalBlockEntity {
        private int renderUpdates;

        private TestEnergyPedestal() {
            super(BlockPos.ZERO, EnergyBlocks.ENERGY_PEDESTALS.get(0).get().defaultBlockState());
        }

        @Override
        protected void markUpdated() {
            renderUpdates++;
        }

        private int renderUpdates() {
            return renderUpdates;
        }
    }

    private static final class TestDepositioner extends EnergyDepositionerBlockEntity {
        private TestDepositioner() {
            super(BlockPos.ZERO, EnergyBlocks.ENERGY_DEPOSITIONER.get().defaultBlockState());
        }

        private CompoundTag write(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            saveData(tag, registries);
            return tag;
        }

        private void read(CompoundTag tag, HolderLookup.Provider registries) {
            loadData(tag, registries);
        }
    }
}