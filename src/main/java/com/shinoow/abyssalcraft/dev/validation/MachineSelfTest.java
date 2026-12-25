package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagItems;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagMenu;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagStorage;
import com.shinoow.abyssalcraft.content.machine.materializer.MaterializerBlockEntity;
import com.shinoow.abyssalcraft.content.machine.materializer.MaterializerMenu;
import com.shinoow.abyssalcraft.content.machine.materializer.Materializers;
import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.content.material.MachineContentItems;
import com.shinoow.abyssalcraft.core.machine.Fuels;
import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.core.menu.MachineMenu;
import com.shinoow.abyssalcraft.core.menu.MenuValues;
import com.shinoow.abyssalcraft.core.recipe.CountedIngredient;
import com.shinoow.abyssalcraft.core.recipe.MaterializationRecipe;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.platform.item.InventoryCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import com.shinoow.abyssalcraft.platform.recipe.RecipeResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public final class MachineSelfTest {

    private MachineSelfTest() {}

    public static void run(HolderLookup.Provider registries) {
        ItemStack bag = new ItemStack(CrystalBagItems.SMALL.get());
        NonNullList<ItemStack> contents = NonNullList.withSize(18, ItemStack.EMPTY);
        contents.set(0, new ItemStack(Crystals.element("carbon").crystal().get(), 2));
        contents.set(1, new ItemStack(Crystals.element("carbon").crystal().get(), 3));
        testContainerSnapshotReplacement(registries);

        CrystalBagStorage.save(bag, contents, registries);

        CountedIngredient fiveShards = new CountedIngredient(Ingredient.of(Crystals.element("carbon").crystal().get()), 5);
        require(CrystalBagStorage.canConsume(bag, List.of(fiveShards), registries), "bag simulation failed");
        require(CrystalBagStorage.consume(bag, List.of(fiveShards), registries), "bag commit failed");
        require(CrystalBagStorage.load(bag, registries).stream().allMatch(ItemStack::isEmpty), "bag did not consume across slots");
        require(!CrystalBagStorage.consume(bag, List.of(fiveShards), registries), "failed consume mutated empty bag");
        ItemStack upgradedBag = new ItemStack(CrystalBagItems.MEDIUM.get());
        ItemDataCompat.upgrade(bag, upgradedBag);
        require(CrystalBagStorage.load(upgradedBag, registries).size() == 36,
            "upgraded bag did not adopt its new capacity");

        testFuels();
        testSaving(registries);

        MaterializationRecipe materialization = new MaterializationRecipe(List.of(
            new CountedIngredient(Ingredient.of(Items.AMETHYST_SHARD), 1),
            new CountedIngredient(Ingredient.of(Items.QUARTZ), 2),
            new CountedIngredient(Ingredient.of(Items.REDSTONE), 3),
            new CountedIngredient(Ingredient.of(Items.GLOWSTONE_DUST), 4),
            new CountedIngredient(Ingredient.of(Items.PRISMARINE_CRYSTALS), 5)),
            RecipeResult.of(new ItemStack(Items.DIAMOND)));
        require(materialization.inputs().size() == 5, "materialization five-input shape failed");

        TestMaterializer materializer = new TestMaterializer();
        materializer.setItem(MaterializerBlockEntity.SLOT_BAG, new ItemStack(CrystalBagItems.SMALL.get()));
        materializer.setItem(MaterializerBlockEntity.SLOT_BOOK, new ItemStack(Items.BLAZE_ROD));
        require(materializer.getItem(MaterializerBlockEntity.SLOT_BOOK).isEmpty(), "materializer accepted a rod as a book");
        TestMaterializer restoredMaterializer = new TestMaterializer();
        restoredMaterializer.read(materializer.write(registries));
        require(CrystalBagStorage.isBag(restoredMaterializer.getItem(MaterializerBlockEntity.SLOT_BAG)),
            "materializer lost its bag in a save");

        testMenuTransfers();

        System.out.println("RR_MACHINE_SELF_TEST_OK");
    }

    private static void testMenuTransfers() {
        for (Machine machine : Machines.ALL) {
            // What a tool is depends on a tag, and there are no tags yet.
            if (machine.fuels() == null) continue;
            Item fuel = machine.fuels().examples().get(0).getItem();
            Inventory inventory = InventoryCompat.empty();
            inventory.setItem(9, new ItemStack(fuel));
            TestMachine block = new TestMachine(machine);
            MachineMenu menu = new MachineMenu(machine, 1, inventory, block, new MenuValues(MachineBlockEntity.DATA_COUNT));
            require(menu.quickMoveStack(null, MachineBlockEntity.SLOT_RESULT + machine.results()).is(fuel)
                && block.getItem(MachineBlockEntity.SLOT_HELPER).is(fuel),
                machine.id() + " does not take its fuel by shift-click");
        }

        Inventory materializerInventory = InventoryCompat.empty();
        materializerInventory.setItem(9, new ItemStack(CrystalBagItems.SMALL.get()));
        materializerInventory.setItem(10, new ItemStack(BookItems.NECRONOMICON.get()));
        TestMaterializer materializer = new TestMaterializer();
        MaterializerMenu materializerMenu = new MaterializerMenu(3, materializerInventory, materializer);
        require(materializerMenu.quickMoveStack(null, 20).is(CrystalBagItems.SMALL.get())
            && CrystalBagStorage.isBag(materializer.getItem(MaterializerBlockEntity.SLOT_BAG)),
            "materializer shift-click did not route the crystal bag");
        require(materializerMenu.quickMoveStack(null, 21).is(BookItems.NECRONOMICON.get())
            && materializer.getItem(MaterializerBlockEntity.SLOT_BOOK).is(BookItems.NECRONOMICON.get()),
            "materializer shift-click did not route the Necronomicon");

        Inventory bagInventory = InventoryCompat.empty();
        InventoryCompat.select(bagInventory, 0);
        bagInventory.setItem(0, new ItemStack(CrystalBagItems.SMALL.get()));
        bagInventory.setItem(9, new ItemStack(Crystals.element("carbon").crystal().get()));
        SimpleContainer bagContents = new SimpleContainer(18);
        CrystalBagMenu bagMenu = new CrystalBagMenu(4, bagInventory, bagContents, InteractionHand.MAIN_HAND);
        require(bagMenu.quickMoveStack(null, 18).is(Crystals.element("carbon").crystal().get())
            && bagContents.getItem(0).is(Crystals.element("carbon").crystal().get()),
            "crystal bag shift-click did not route a crystal");
        require(bagMenu.quickMoveStack(null, 45).isEmpty()
            && bagInventory.getItem(0).is(CrystalBagItems.SMALL.get()),
            "crystal bag menu allowed moving its host stack");
    }

    private static void testFuels() {
        Fuels transmutator = Machines.TRANSMUTATOR.fuels();
        ItemStack gem = new ItemStack(MachineContentItems.TRANSMUTATION_GEM.get());
        ItemStack coralium = new ItemStack(ModFluids.CORALIUM.bucket());
        require(Machines.CRYSTALLIZER.fuels().ticks(new ItemStack(Items.BLAZE_POWDER)) == 1200
            && Machines.CRYSTALLIZER.fuels().ticks(new ItemStack(Crystals.element("carbon").cluster().get())) == 1800
            && transmutator.ticks(new ItemStack(Items.BLAZE_ROD)) == 2400 && transmutator.ticks(gem) == 10000
            && transmutator.ticks(coralium) == 20000 && !transmutator.isFuel(new ItemStack(Items.COAL)),
            "fuels burn for the wrong time");
        ItemStack usedGem = MachineItemCompat.craftingRemainder(gem);
        require(usedGem.is(gem.getItem()) && usedGem.getDamageValue() == 1, "a transmutation gem does not come back used");
        usedGem.setDamageValue(usedGem.getMaxDamage() - 1);
        require(MachineItemCompat.craftingRemainder(usedGem).isEmpty(), "a spent transmutation gem comes back");
        require(MachineItemCompat.craftingRemainder(coralium).is(Items.BUCKET), "a bucket of liquid coralium leaves no bucket");
    }

    private static void testSaving(HolderLookup.Provider registries) {
        for (Machine machine : Machines.ALL) {
            TestMachine block = new TestMachine(machine);
            block.read(DataCompat.written(registries, out -> {
                NonNullList<ItemStack> items = NonNullList.withSize(block.getContainerSize(), ItemStack.EMPTY);
                items.set(MachineBlockEntity.SLOT_RESULT, new ItemStack(Items.QUARTZ, 3));
                out.putItems(items);
                out.putString("Recipe", "abyssalcraft:self_test");
                out.putInt("Progress", 80);
                out.putInt("Burn", 2321);
                out.putFloat("Experience0", 0.2F);
            }));
            DataReader saved = block.write(registries);
            require(block.getItem(MachineBlockEntity.SLOT_RESULT).getCount() == 3 && saved.itemCount() == 1
                && saved.getString("Recipe").equals("abyssalcraft:self_test") && saved.getInt("Progress") == 80
                && saved.getInt("Burn") == 2321 && saved.getFloat("Experience0") == 0.2F,
                machine.id() + " loses its work in a save");
            require(!block.canPlaceItem(MachineBlockEntity.SLOT_RESULT, new ItemStack(Items.QUARTZ))
                && block.getSlotsForFace(Direction.UP).length == 1 && block.getSlotsForFace(Direction.NORTH).length == 1
                && block.getSlotsForFace(Direction.DOWN).length == machine.results() + 1,
                machine.id() + " has the wrong slots at its sides");
        }
    }

    private static void testContainerSnapshotReplacement(HolderLookup.Provider registries) {
        NonNullList<ItemStack> clientItems = NonNullList.withSize(1, ItemStack.EMPTY);
        clientItems.set(0, new ItemStack(Items.DIAMOND));
        NonNullList<ItemStack> serverItems = NonNullList.withSize(1, ItemStack.EMPTY);
        DataCompat.written(registries, out -> out.putItems(serverItems)).getItems(clientItems);
        require(clientItems.get(0).isEmpty(), "empty inventory snapshot retained a stale client item");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static final class TestMachine extends MachineBlockEntity {

        private TestMachine(Machine machine) {
            super(machine, BlockPos.ZERO, machine.block().defaultBlockState());
        }

        private DataReader write(HolderLookup.Provider registries) {
            return DataCompat.written(registries, this::saveData);
        }

        private void read(DataReader saved) {
            loadData(saved);
        }
    }

    private static final class TestMaterializer extends MaterializerBlockEntity {

        private TestMaterializer() {
            super(BlockPos.ZERO, Materializers.MATERIALIZER.get().defaultBlockState());
        }

        private DataReader write(HolderLookup.Provider registries) {
            return DataCompat.written(registries, this::saveData);
        }

        private void read(DataReader saved) {
            loadData(saved);
        }
    }
}
