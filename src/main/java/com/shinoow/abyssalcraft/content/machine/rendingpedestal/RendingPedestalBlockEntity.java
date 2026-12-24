package com.shinoow.abyssalcraft.content.machine.rendingpedestal;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.shinoow.abyssalcraft.content.equipment.Rending;
import com.shinoow.abyssalcraft.content.equipment.StaffOfRendingItem;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.energy.PEUtils;
import com.shinoow.abyssalcraft.core.machine.InventoryEnergyBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;

/** Rends the creatures around it with the staff that stands on it, for Potential Energy. */
public class RendingPedestalBlockEntity extends InventoryEnergyBlockEntity
        implements MenuProvider, TickingBlockEntity, WorldlyContainer {

    public static final int SLOT_ENERGY = 0;
    public static final int SLOT_STAFF = 1;
    /** The first of the results. Each energy has its own slot, in the order of {@link RendingRecipe#all}. */
    public static final int SLOT_RESULT = 2;
    public static final int RESULTS = 4;
    public static final int SLOT_COUNT = SLOT_RESULT + RESULTS;
    public static final int MAX_ENERGY = 5000;
    /** The container data holds the stored energies, and then the Potential Energy. */
    public static final int DATA_PE = RESULTS;
    public static final int DATA_COUNT = DATA_PE + 1;

    private static final int PULSE = 40;
    private static final float ENERGY_PER_TICK = 20.0F;
    private static final int[] RESULT_SLOTS = {2, 3, 4, 5};
    private static final int[] NO_SLOTS = {};

    private final Map<String, Integer> stored = new TreeMap<>();
    private List<RendingRecipe> energies = List.of();
    private int age;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index == DATA_PE) return Mth.floor(getContainedEnergy());
            return index < energies.size() ? Math.min(stored(energies.get(index).energy()), Short.MAX_VALUE) : 0;
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public RendingPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(RendingPedestals.RENDING_PEDESTAL_BE.get(), pos, state, SLOT_COUNT, MAX_ENERGY);
    }

    @Override
    public void serverTick() {
        takeEnergy();
        if (age++ % PULSE == 0) {
            energies = RendingRecipe.all(level);
            ItemStack staff = getItem(SLOT_STAFF);
            if (staff.getItem() instanceof StaffOfRendingItem item) {
                empty(staff, energies);
                rend(item.rending(staff).drainAmount(staff));
            }
            produce(energies);
        }
    }

    public void takeEnergy() {
        PEUtils.transferFromItem(getItem(SLOT_ENERGY), this, ENERGY_PER_TICK);
    }

    /** Takes over what the staff holds. */
    public void empty(ItemStack staff, List<RendingRecipe> energies) {
        for (RendingRecipe energy : energies) {
            int amount = Rending.stored(staff, energy.energy());
            if (amount == 0) continue;
            store(energy.energy(), stored(energy.energy()) + amount);
            Rending.store(staff, energy.energy(), 0);
        }
    }

    private void rend(int amount) {
        AABB area = new AABB(worldPosition).inflate(15.0D, 3.0D, 15.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
            float cost = target.getMaxHealth() / 2.0F;
            if (getContainedEnergy() < cost) continue;
            for (RendingRecipe energy : energies) {
                if (!Rending.matches(energy, target)) continue;
                if (target.hurt(target.damageSources().magic(), amount)) {
                    consumeEnergy(cost);
                    store(energy.energy(), stored(energy.energy()) + amount);
                }
                break;
            }
        }
    }

    /** Turns every full store into its result while there is room. */
    public void produce(List<RendingRecipe> energies) {
        for (int index = 0; index < Math.min(RESULTS, energies.size()); index++) {
            RendingRecipe energy = energies.get(index);
            int slot = SLOT_RESULT + index;
            int amount = stored(energy.energy());
            for (; amount >= energy.amount() && hasRoom(slot, energy.result()); amount -= energy.amount()) {
                items.set(slot, energy.result().copyWithCount(items.get(slot).getCount() + energy.result().getCount()));
            }
            store(energy.energy(), amount);
        }
    }

    private boolean hasRoom(int slot, ItemStack result) {
        ItemStack stack = items.get(slot);
        return stack.isEmpty() || ItemDataCompat.isSame(stack, result)
            && stack.getCount() + result.getCount() <= stack.getMaxStackSize();
    }

    public int stored(String energy) {
        return stored.getOrDefault(energy, 0);
    }

    public void store(String energy, int amount) {
        if (amount == stored(energy)) return;
        if (amount > 0) stored.put(energy, amount);
        else stored.remove(energy);
        setChanged();
    }

    /** What the pedestal holds of each energy that it has. */
    public Map<String, Integer> stored() {
        return Collections.unmodifiableMap(stored);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(slot, stack);
    }

    static boolean accepts(int slot, ItemStack stack) {
        return slot == SLOT_ENERGY && stack.getItem() instanceof IEnergyContainerItem
            || slot == SLOT_STAFF && stack.getItem() instanceof StaffOfRendingItem;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? RESULT_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && slot >= SLOT_RESULT;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (slot == SLOT_STAFF) markUpdated();
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack removed = super.removeItem(slot, count);
        if (slot == SLOT_STAFF && !removed.isEmpty()) markUpdated();
        return removed;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.abyssalcraft.rending_pedestal");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new RendingPedestalMenu(windowId, inventory, this, data);
    }

    @Override
    protected void saveEnergyData(DataWriter out) {
        DataWriter energies = out.child("Rending");
        stored.forEach(energies::putInt);
    }

    @Override
    protected void loadEnergyData(DataReader in) {
        stored.clear();
        DataReader energies = in.child("Rending");
        for (String energy : energies.keys()) stored.put(energy, energies.getInt(energy));
    }
}
