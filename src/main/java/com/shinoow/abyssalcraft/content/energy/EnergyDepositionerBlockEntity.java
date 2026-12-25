package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.content.building.DarklandsBlocks;
import com.shinoow.abyssalcraft.content.tablet.StoneTabletItem;
import com.shinoow.abyssalcraft.content.tablet.StoneTabletStorage;
import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.IEnergyManipulator;
import com.shinoow.abyssalcraft.core.energy.Manipulation;
import com.shinoow.abyssalcraft.core.energy.ManipulatorState;
import com.shinoow.abyssalcraft.core.machine.InventoryEnergyBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.menu.MenuValues;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.world.ChunkColumns;
import com.shinoow.abyssalcraft.platform.world.BiomeMutationCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Releases the energy of a filled stone tablet, which corrupts the land around, and feeds collectors with it. */
public class EnergyDepositionerBlockEntity extends InventoryEnergyBlockEntity
    implements IEnergyManipulator, TickingBlockEntity, MenuProvider, WorldlyContainer {

    public static final int SLOT_TABLET = 0;
    public static final int SLOT_EMPTIED = 1;
    public static final int PROCESS_DURATION = 200;

    /** The numbers of the menu after the energy and its limit. */
    static final int DATA_PROCESSING = 2;
    static final int DATA_TOLERANCE = 3;
    static final int DATA_COLLECTORS = 4;
    static final int DATA_AMPLIFIER = 5;
    static final int DATA_COUNT = 6;

    private static final int MAX_ENERGY = 10000;
    private static final int TOLERANCE_LIMIT = 200;
    private static final int CORRUPTION_RADIUS = 8;
    /** The columns of land that a tablet can corrupt. */
    private static final int COLUMNS = (2 * CORRUPTION_RADIUS + 1) * (2 * CORRUPTION_RADIUS + 1);
    private static final int[] INPUT_SLOT = {SLOT_TABLET};
    private static final int[] OUTPUT_SLOT = {SLOT_EMPTIED};
    private static final int[] NO_SLOTS = {};

    private final ManipulatorState manipulator = new ManipulatorState(this::setChanged);
    private int processingTime;
    /** The tablet at work. Nobody can take it out, or its content would stay while its energy is gone. */
    private ItemStack processingStack = ItemStack.EMPTY;

    private final MenuValues values = new MenuValues(() -> (int) getContainedEnergy(), this::getMaxEnergy, () -> processingTime,
        manipulator::tolerance, () -> manipulator.collectors().size(),
        () -> manipulator.amplifier() == null ? -1 : manipulator.amplifier().ordinal());

    public EnergyDepositionerBlockEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.ENERGY_DEPOSITIONER_BE.get(), pos, state, 2, MAX_ENERGY);
    }

    @Override
    public void serverTick() {
        processTablet();
        if (!(level instanceof ServerLevel server) || !Manipulation.isBeat(server, worldPosition)
            || !Manipulation.standsAlone(server, worldPosition)) return;
        Manipulation.feedCollectors(server, worldPosition, this);
        if (manipulator.overflows(TOLERANCE_LIMIT)) {
            Manipulation.overload(server, worldPosition, DeityType.random(server.getRandom()));
        }
    }

    public void processTablet() {
        if (!getItem(SLOT_EMPTIED).isEmpty()) return;
        if (processingStack.isEmpty()) {
            if (!accepts(getItem(SLOT_TABLET))) return;
            processingStack = removeItemNoUpdate(SLOT_TABLET);
            processingTime = 0;
            markUpdated();
        }
        float energy = StoneTabletStorage.potentialEnergy(processingStack);
        float released = energy * processingTime / PROCESS_DURATION;
        processingTime++;
        addEnergy(energy * processingTime / PROCESS_DURATION - released);
        if (processingTime < PROCESS_DURATION) {
            setChanged();
            return;
        }
        ItemStack emptied = removeProcessingStack();
        StoneTabletStorage.clear(emptied);
        if (level instanceof ServerLevel server && server.getRandom().nextInt(COLUMNS) < corruptLand(server)) {
            StoneTabletStorage.setCursed(emptied, true);
        }
        items.set(SLOT_EMPTIED, emptied);
        markUpdated();
    }

    /** Whether it empties a tablet. Clients know it as well. */
    boolean isWorking() {
        return !processingStack.isEmpty();
    }

    /** Turns land around into Darklands, the faster the more there already is, and returns how many columns are Darklands then. */
    private int corruptLand(ServerLevel level) {
        int dark = 0;
        List<BlockPos> others = new ArrayList<>();
        for (BlockPos column : BlockPos.betweenClosed(worldPosition.offset(-CORRUPTION_RADIUS, 0, -CORRUPTION_RADIUS),
                worldPosition.offset(CORRUPTION_RADIUS, 0, CORRUPTION_RADIUS))) {
            Holder<Biome> biome = level.getBiome(column);
            if (biome.is(ACBiomes.IS_DARKLANDS)) dark++;
            else if (biome.is(BiomeTags.IS_OVERWORLD)) others.add(column.immutable());
        }
        Map<ChunkPos, ChunkColumns> corrupted = new HashMap<>();
        for (BlockPos column : others) {
            if (level.getRandom().nextInt(COLUMNS) > dark) continue;
            dark++;
            corrupted.computeIfAbsent(LevelCompat.chunkPos(column), chunk -> new ChunkColumns()).add(column);
        }
        corrupted.forEach((pos, columns) -> {
            LevelChunk chunk = level.getChunkAt(pos.getWorldPosition());
            DarklandsBlocks.corrupt(level, chunk, columns);
            BiomeMutationCompat.rewrite(level, chunk, columns::hasAnyInCell, biome -> ACBiomes.DARKLANDS);
        });
        return dark;
    }

    /** Whether it can empty this tablet. */
    static boolean accepts(ItemStack stack) {
        return stack.getItem() instanceof StoneTabletItem && StoneTabletStorage.hasInventory(stack) && !StoneTabletStorage.isCursed(stack);
    }

    @Override
    public ManipulatorState manipulator() {
        return manipulator;
    }

    @Override
    public float getEnergyQuanta() {
        float quanta = manipulator.isActive() ? 20.0F * Math.max(getAmplifier(AmplifierType.POWER), 1.0F) : 15.0F;
        return Math.min(quanta, getContainedEnergy());
    }

    @Override
    public void spend(float energy) {
        consumeEnergy(energy);
    }

    @Override
    protected void saveEnergyData(DataWriter out) {
        manipulator.save(out);
        out.putInt("ProcessingTime", processingTime);
        out.putItem("ProcessingStack", processingStack);
    }

    @Override
    protected void loadEnergyData(DataReader in) {
        manipulator.load(in);
        processingTime = in.getInt("ProcessingTime");
        processingStack = in.getItem("ProcessingStack");
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_TABLET && accepts(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? INPUT_SLOT : side == Direction.DOWN ? OUTPUT_SLOT : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.UP && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && slot == SLOT_EMPTIED;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.abyssalcraft.energy_depositioner");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new EnergyDepositionerMenu(windowId, inventory, this, values);
    }

    public int processingTime() {
        return processingTime;
    }

    public ItemStack processingStack() {
        return processingStack;
    }

    @Override
    protected void onBroken(ServerLevel level) {
        super.onBroken(level);
        Block.popResource(level, worldPosition, removeProcessingStack());
    }

    private ItemStack removeProcessingStack() {
        ItemStack stack = processingStack;
        processingStack = ItemStack.EMPTY;
        processingTime = 0;
        setChanged();
        return stack;
    }
}
