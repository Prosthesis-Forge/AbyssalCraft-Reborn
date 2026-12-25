package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.equipment.Rending;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalBlock;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.machine.EnergyDropBlock;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.recipe.RecipeResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class RendingPedestalSelfTest {

    private static final RendingRecipe FIRST = recipe("first", 100, Items.DIAMOND);
    private static final RendingRecipe SECOND = recipe("second", 200, Items.EMERALD);
    private static final List<RendingRecipe> ENERGIES = List.of(FIRST, SECOND);

    private RendingPedestalSelfTest() {}

    public static void run(HolderLookup.Provider registries) {
        TestPedestal pedestal = new TestPedestal();
        ItemStack book = new ItemStack(BookItems.NECRONOMICON.get());
        IEnergyContainerItem energy = (IEnergyContainerItem) book.getItem();
        energy.setEnergy(book, 75.0F);
        pedestal.setItem(RendingPedestalBlockEntity.SLOT_ENERGY, book);
        pedestal.takeEnergy();
        require(pedestal.getContainedEnergy() == 20.0F && energy.getContainedEnergy(book) == 55.0F,
            "the pedestal does not take 20 PE a tick");

        ItemStack staff = new ItemStack(RitualItems.STAFF_OF_RENDING.get());
        Rending.store(staff, "first", 107);
        Rending.store(staff, "second", 407);
        pedestal.setItem(RendingPedestalBlockEntity.SLOT_STAFF, staff);
        pedestal.empty(staff, ENERGIES);
        require(Rending.stored(staff, "first") == 0 && Rending.stored(staff, "second") == 0
            && pedestal.stored("first") == 107 && pedestal.stored("second") == 407, "the pedestal does not empty the staff");

        pedestal.setItem(RendingPedestalBlockEntity.SLOT_RESULT, new ItemStack(Items.COBBLESTONE));
        pedestal.produce(ENERGIES);
        ItemStack made = pedestal.getItem(RendingPedestalBlockEntity.SLOT_RESULT + 1);
        require(pedestal.stored("first") == 107, "a blocked result uses up its energy");
        require(made.is(Items.EMERALD) && made.getCount() == 2 && pedestal.stored("second") == 7,
            "the pedestal makes the wrong result or loses what is left");
        pedestal.setItem(RendingPedestalBlockEntity.SLOT_RESULT, ItemStack.EMPTY);
        pedestal.produce(ENERGIES);
        require(pedestal.getItem(RendingPedestalBlockEntity.SLOT_RESULT).is(Items.DIAMOND) && pedestal.stored("first") == 7,
            "the pedestal does not go on once there is room");

        pedestal.setEnergy(321.5F);
        TestPedestal restored = new TestPedestal();
        restored.read(pedestal.write(registries));
        require(restored.getContainedEnergy() == 321.5F && restored.stored().equals(pedestal.stored()),
            "the pedestal loses energy in a save");
        ItemStack dropped = RendingPedestalBlock.stackWithState(
            RendingPedestals.RENDING_PEDESTAL.get().defaultBlockState(), restored);
        require(ItemDataCompat.getFloat(dropped, EnergyDropBlock.ENERGY_KEY) == 321.5F && Rending.stored(dropped, "second") == 7,
            "the pedestal loses energy when it is broken");

        require(Arrays.equals(restored.getSlotsForFace(Direction.DOWN), new int[] {2, 3, 4, 5})
            && restored.getSlotsForFace(Direction.UP).length == 0
            && restored.canTakeItemThroughFace(2, restored.getItem(2), Direction.DOWN)
            && !restored.canTakeItemThroughFace(2, restored.getItem(2), Direction.NORTH),
            "the pedestal has the wrong slots at its sides");
        int updates = pedestal.updates;
        require(!pedestal.removeItem(RendingPedestalBlockEntity.SLOT_STAFF, 1).isEmpty() && pedestal.updates == updates + 1,
            "taking the staff away does not show");
        System.out.println("RR_RENDING_PEDESTAL_SELF_TEST_OK");
    }

    private static RendingRecipe recipe(String energy, int amount, Item result) {
        return new RendingRecipe(energy, CreatureKinds.SHADOW, Optional.empty(), amount, RecipeResult.of(new ItemStack(result)));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static final class TestPedestal extends RendingPedestalBlockEntity {

        private int updates;

        private TestPedestal() {
            super(BlockPos.ZERO, RendingPedestals.RENDING_PEDESTAL.get().defaultBlockState());
        }

        private DataReader write(HolderLookup.Provider registries) {
            return DataCompat.written(registries, this::saveData);
        }

        private void read(DataReader saved) {
            loadData(saved);
        }

        @Override
        protected void markUpdated() {
            updates++;
        }
    }
}
