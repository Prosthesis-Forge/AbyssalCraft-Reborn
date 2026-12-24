package com.shinoow.abyssalcraft.content.machine.brewing;

import java.util.stream.IntStream;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.machine.InventoryBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.CapabilityAccess;
import com.shinoow.abyssalcraft.platform.machine.BrewingHooksCompat;
import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import com.shinoow.abyssalcraft.platform.plague.PotionBrewingCompat;

/** A brewing stand that pushes its finished potions into the inventory in front of it, such as the next stand. */
public final class BrewingStandBlockEntity extends InventoryBlockEntity
        implements MenuProvider, TickingBlockEntity, WorldlyContainer {

    static final int POTIONS = 3;
    public static final int SLOT_INGREDIENT = POTIONS;
    public static final int SLOT_FUEL = 4;
    public static final int SLOT_FINISHED = 5;
    public static final int SLOT_COUNT = SLOT_FINISHED + POTIONS;
    private static final int[] SLOTS_UP = {SLOT_INGREDIENT};
    private static final int[] SLOTS_DOWN = {5, 6, 7};
    private static final int[] SLOTS_SIDE = {0, 1, 2, SLOT_FUEL};
    private static final int FUEL_PER_POWDER = 20;
    static final int BREW_DURATION = 400;
    private static final int PUSH_INTERVAL = 20;

    static final int DATA_BREW_TIME = 0;
    static final int DATA_FUEL = 1;
    static final int DATA_COUNT = 2;

    private int brewTime;
    private int fuel;
    private Item ingredient;
    /** Whether the potions react to the ingredient, or null after a change. */
    private Boolean canBrew;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return index == DATA_BREW_TIME ? brewTime : fuel;
        }

        @Override
        public void set(int index, int value) {
            if (index == DATA_BREW_TIME) brewTime = value;
            else fuel = value;
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public BrewingStandBlockEntity(BlockPos pos, BlockState state) {
        super(BrewingStands.BREWING_STAND_BE.get(), pos, state, SLOT_COUNT);
    }

    static boolean holdsPotion(int slot) {
        return slot < POTIONS || slot >= SLOT_FINISHED;
    }

    static boolean accepts(Level level, int slot, ItemStack stack) {
        if (slot == SLOT_FUEL) return stack.is(Items.BLAZE_POWDER);
        return slot == SLOT_INGREDIENT ? PotionBrewingCompat.isIngredient(level, stack) : PotionBrewingCompat.isInput(level, stack);
    }

    @Override
    public void serverTick() {
        ItemStack powder = getItem(SLOT_FUEL);
        if (fuel <= 0 && powder.is(Items.BLAZE_POWDER)) {
            fuel = FUEL_PER_POWDER;
            powder.shrink(1);
            setChanged();
        }
        if (brewTime > 0) {
            if (!canBrew() || ingredient != getItem(SLOT_INGREDIENT).getItem()) {
                brewTime = 0;
                setChanged();
            } else if (--brewTime == 0) {
                brew();
            }
        } else if (fuel > 0 && canBrew()) {
            fuel--;
            brewTime = BREW_DURATION;
            ingredient = getItem(SLOT_INGREDIENT).getItem();
            setChanged();
        }
        if (level.getGameTime() % PUSH_INTERVAL == 0) pushPotions();
    }

    @Override
    public void setChanged() {
        canBrew = null;
        super.setChanged();
    }

    /** Whether any potion reacts to the ingredient, and each that does has room to go. */
    private boolean canBrew() {
        if (canBrew == null) {
            int[] reacting = IntStream.range(0, POTIONS).filter(this::reacts).toArray();
            canBrew = reacting.length > 0 && IntStream.of(reacting).allMatch(slot -> getItem(SLOT_FINISHED + slot).isEmpty());
        }
        return canBrew;
    }

    private boolean reacts(int slot) {
        return PotionBrewingCompat.hasMix(level, getItem(slot), getItem(SLOT_INGREDIENT));
    }

    private void brew() {
        if (BrewingHooksCompat.onAttempt(items)) return;
        ItemStack used = getItem(SLOT_INGREDIENT);
        for (int slot = 0; slot < POTIONS; slot++) {
            if (reacts(slot)) items.set(slot, PotionBrewingCompat.mix(level, used, getItem(slot)));
        }
        ItemStack remainder = MachineItemCompat.craftingRemainder(used.copyWithCount(1));
        used.shrink(1);
        if (used.isEmpty()) items.set(SLOT_INGREDIENT, remainder);
        else Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), remainder);
        BrewingHooksCompat.onBrewed(items);
        for (int slot = 0; slot < POTIONS; slot++) {
            if (getItem(SLOT_FINISHED + slot).isEmpty()) items.set(SLOT_FINISHED + slot, removeItemNoUpdate(slot));
        }
        setChanged();
        level.levelEvent(LevelEvent.SOUND_BREWING_STAND_BREW, worldPosition, 0);
    }

    private void pushPotions() {
        CapabilityAccess.ItemView front = null;
        for (int slot = SLOT_FINISHED; slot < SLOT_COUNT; slot++) {
            ItemStack potion = getItem(slot);
            if (potion.isEmpty()) continue;
            if (front == null) {
                Direction facing = getBlockState().getValue(BrewingStandBlock.FACING);
                front = CapabilityAccess.itemView(level, worldPosition.relative(facing), facing.getOpposite());
                if (front == null) return;
            }
            ItemStack rest = front.insert(potion.copy(), false);
            if (rest.getCount() < potion.getCount()) setItem(slot, rest);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(level, slot, stack) && (!holdsPotion(slot) || getItem(slot).isEmpty());
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? SLOTS_UP : side == Direction.DOWN ? SLOTS_DOWN : SLOTS_SIDE;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == SLOT_INGREDIENT && stack.is(Items.GLASS_BOTTLE) || side == Direction.DOWN && slot >= SLOT_FINISHED;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.abyssalcraft.sequential_brewing_stand");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new BrewingStandMenu(windowId, inventory, this, dataAccess);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("BrewTime", brewTime);
        out.putInt("Fuel", fuel);
        if (ingredient != null) out.putString("Ingredient", BuiltInRegistries.ITEM.getKey(ingredient).toString());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        brewTime = in.getInt("BrewTime");
        fuel = in.getInt("Fuel");
        ingredient = in.has("Ingredient")
            ? BuiltInRegistries.ITEM.getOptional(ACRef.parse(in.getString("Ingredient"))).orElse(null) : null;
        canBrew = null;
    }
}
