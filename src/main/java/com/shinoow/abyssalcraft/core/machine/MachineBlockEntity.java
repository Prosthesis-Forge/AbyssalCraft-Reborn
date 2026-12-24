package com.shinoow.abyssalcraft.core.machine;

import java.util.Objects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.shinoow.abyssalcraft.core.menu.MachineMenu;
import com.shinoow.abyssalcraft.core.recipe.MachineRecipe;
import com.shinoow.abyssalcraft.core.recipe.RecipeFinder;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/**
 * The work of a {@link Machine}. Pipes and hoppers put the input in from above and the helper from the sides, and take
 * the results and what is left of the fuel from below.
 */
public class MachineBlockEntity extends InventoryBlockEntity implements WorldlyContainer, MenuProvider {

    public static final int SLOT_INPUT = 0;
    public static final int SLOT_HELPER = 1;
    /** The first of the results. */
    public static final int SLOT_RESULT = 2;

    /** How much of the work is done, and how much of the fuel is left, in parts of {@link #WHOLE}. */
    public static final int DATA_PROGRESS = 0;
    public static final int DATA_BURN = 1;
    public static final int DATA_COUNT = 2;
    public static final int WHOLE = 100;

    private static final int[] TOP_SLOTS = {SLOT_INPUT};
    private static final int[] SIDE_SLOTS = {SLOT_HELPER};

    private final Machine machine;
    private final RecipeFinder recipes;
    private final int[] bottomSlots;
    /** The experience for each item in a result slot: the average, if it holds the results of several recipes. */
    private final float[] experience;
    private ResourceLocation recipe;
    private int progress;
    private int time = MachineRecipe.USUAL_TIME;
    private int burn;
    private int fuel;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == DATA_PROGRESS ? share(progress, time) : share(burn, fuel);
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public MachineBlockEntity(Machine machine, BlockPos pos, BlockState state) {
        super(machine.blockEntity(), pos, state, SLOT_RESULT + machine.results());
        this.machine = machine;
        this.recipes = new RecipeFinder(machine.recipes());
        this.experience = new float[machine.results()];
        this.bottomSlots = new int[machine.results() + 1];
        for (int result = 0; result < machine.results(); result++) bottomSlots[result] = SLOT_RESULT + result;
        bottomSlots[machine.results()] = SLOT_HELPER;
    }

    void tick() {
        boolean moved = false;
        boolean counted = burn > 0;
        if (burn > 0) burn--;

        DataRecipeCompat.Entry<MachineRecipe> entry = recipes.find(level, items.get(SLOT_INPUT), items.get(SLOT_HELPER));
        ResourceLocation id = entry == null ? null : entry.id();
        if (!Objects.equals(id, recipe)) {
            recipe = id;
            counted |= progress > 0;
            progress = 0;
        }

        boolean working = false;
        // Without room for the results the work stops where it is.
        if (entry != null && hasRoom(entry.value())) {
            time = entry.value().time();
            if (machine.fuels() != null && burn == 0) moved = burnFuel();
            working = machine.fuels() == null || burn > 0;
            counted |= working || progress > 0;
            progress = working ? progress + 1 : 0;
            if (progress >= time) {
                progress = 0;
                finish(entry.value());
                moved = true;
            }
        }

        showLight(machine.fuels() == null ? working : burn > 0);
        if (moved) {
            setChanged();
        } else if (counted) {
            level.blockEntityChanged(worldPosition);
        }
    }

    /** Rounded up, so that anything at all shows. */
    private static int share(int part, int whole) {
        return whole == 0 ? 0 : Mth.ceil((float) part * WHOLE / whole);
    }

    private void showLight(boolean lit) {
        if (getBlockState().getValue(MachineBlock.LIT) != lit) {
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(MachineBlock.LIT, lit));
        }
    }

    private boolean burnFuel() {
        int ticks = machine.fuels().ticks(items.get(SLOT_HELPER));
        if (ticks == 0) return false;
        burn = ticks;
        fuel = ticks;
        useUp(SLOT_HELPER);
        return true;
    }

    private boolean hasRoom(MachineRecipe recipe) {
        return hasRoom(SLOT_RESULT, recipe.result())
            && (machine.results() == 1 || hasRoom(SLOT_RESULT + 1, recipe.secondaryResult()));
    }

    private boolean hasRoom(int slot, ItemStack made) {
        ItemStack stack = items.get(slot);
        return made.isEmpty() || stack.isEmpty()
            || ItemDataCompat.isSame(stack, made) && stack.getCount() + made.getCount() <= stack.getMaxStackSize();
    }

    private void finish(MachineRecipe recipe) {
        add(0, recipe.result(), recipe.experience());
        if (machine.results() > 1) add(1, recipe.secondaryResult(), recipe.experience());
        useUp(SLOT_INPUT);
        if (machine.fuels() == null) DurabilityCompat.wear(items.get(SLOT_HELPER), 1, (ServerLevel) level);
    }

    private void add(int result, ItemStack made, float experienceForEach) {
        if (made.isEmpty()) return;
        ItemStack stack = items.get(SLOT_RESULT + result);
        int before = stack.getCount();
        int after = before + made.getCount();
        experience[result] = (experience[result] * before + experienceForEach * made.getCount()) / after;
        items.set(SLOT_RESULT + result, made.copyWithCount(after));
    }

    /** Takes one item from the slot and leaves what remains of it, such as an empty bucket. */
    private void useUp(int slot) {
        ItemStack stack = items.get(slot);
        ItemStack remainder = MachineItemCompat.craftingRemainder(stack);
        stack.shrink(1);
        if (stack.isEmpty()) items.set(slot, remainder);
    }

    /** Gives the player the experience for results that they took. */
    public void giveExperience(Player player, int slot, int count) {
        if (level instanceof ServerLevel serverLevel) {
            award(serverLevel, player.position(), experience[slot - SLOT_RESULT] * count);
        }
    }

    void dropExperience(ServerLevel level) {
        float total = 0.0F;
        for (int result = 0; result < experience.length; result++) {
            total += experience[result] * items.get(SLOT_RESULT + result).getCount();
        }
        award(level, Vec3.atCenterOf(worldPosition), total);
    }

    /** A fraction of a point is a chance for a whole one. */
    private static void award(ServerLevel level, Vec3 place, float amount) {
        int points = Mth.floor(amount);
        if (level.random.nextFloat() < amount - points) points++;
        if (points > 0) ExperienceOrb.award(level, place, points);
    }

    @Override
    public Component getDisplayName() {
        return machine.title();
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new MachineMenu(machine, windowId, inventory, this, data);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT || slot == SLOT_HELPER && machine.isHelper(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return switch (side) {
            case UP -> TOP_SLOTS;
            case DOWN -> bottomSlots;
            default -> SIDE_SLOTS;
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= SLOT_RESULT || slot == SLOT_HELPER && !machine.isHelper(stack);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        if (recipe != null) out.putString("Recipe", recipe.toString());
        out.putInt("Progress", progress);
        out.putInt("Time", time);
        out.putInt("Burn", burn);
        out.putInt("Fuel", fuel);
        for (int result = 0; result < experience.length; result++) out.putFloat("Experience" + result, experience[result]);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        recipe = in.has("Recipe") ? ACRef.parse(in.getString("Recipe")) : null;
        progress = in.getInt("Progress");
        time = in.getInt("Time", MachineRecipe.USUAL_TIME);
        burn = in.getInt("Burn");
        fuel = in.getInt("Fuel");
        for (int result = 0; result < experience.length; result++) experience[result] = in.getFloat("Experience" + result);
    }
}
