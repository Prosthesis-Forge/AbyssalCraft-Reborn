package com.shinoow.abyssalcraft.platform.block;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

//? if forge {
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.WorldlyContainer;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
//?} else {
/*import com.shinoow.abyssalcraft.core.ModInfo;
import net.minecraft.core./^? if >=26.4 {^//^HolderGetter^//^?} else {^/HolderLookup/^?}^/;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.WorldlyContainer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
*///?}

//? if >=26.1 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
*///?} else if >=1.21 {
/*import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
*///?}

/** A block entity that saves through {@link DataWriter} and offers its inventory, if it has sides, to the pipes of any mod. */
public abstract class BlockEntityCompat extends BlockEntity {

    //? if forge {
    private final Map<Direction, LazyOptional<IItemHandler>> sidedItemHandlers = new EnumMap<>(Direction.class);
    private LazyOptional<IItemHandler> unsidedItemHandler = LazyOptional.empty();
    //?}

    protected BlockEntityCompat(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Makes the block entity of a block. */
    @FunctionalInterface
    public interface Factory<T extends BlockEntity> {

        T create(BlockPos pos, BlockState state);
    }

    @SafeVarargs
    public static <T extends BlockEntity> Supplier<BlockEntityType<T>> register(ModRegistrar<BlockEntityType<?>> registrar, String id,
                                                                                Factory<T> factory, Supplier<? extends Block>... blocks) {
        return register(registrar, id, factory, List.of(blocks));
    }

    public static <T extends BlockEntity> Supplier<BlockEntityType<T>> register(ModRegistrar<BlockEntityType<?>> registrar, String id,
                                                                                Factory<T> factory,
                                                                                Collection<? extends Supplier<? extends Block>> blocks) {
        return registrar.register(id, () -> {
            Block[] valid = blocks.stream().map(Supplier::get).toArray(Block[]::new);
            //? if >=26.1 {
            /*return new BlockEntityType<>(factory::create, valid);
            *///?} else {
            return BlockEntityType.Builder.of(factory::create, valid).build(null);
            //?}
        });
    }

    //? if >=26.1 {
    /*@Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveData(DataCompat.writer(output));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadData(DataCompat.reader(input));
    }
    *///?} else if >=1.21 {
    /*@Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveData(DataCompat.writer(tag, registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loadData(DataCompat.reader(tag, registries));
    }
    *///?} else {
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveData(DataCompat.writer(tag, null));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        loadData(DataCompat.reader(tag, null));
    }
    //?}

    /** The block is being broken or replaced: what lies in the inventory falls down. */
    protected void onBroken(ServerLevel level) {
        if (this instanceof Container inventory) Containers.dropContents(level, worldPosition, inventory);
    }

    //? if >=26.1 {
    /*@Override
    public final void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel server) onBroken(server);
    }
    *///?} else {
    static void breakAt(ServerLevel level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof BlockEntityCompat broken) broken.onBroken(level);
        else if (blockEntity instanceof Container inventory) Containers.dropContents(level, pos, inventory);
    }
    //?}

    protected abstract void saveData(DataWriter out);

    protected abstract void loadData(DataReader in);

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21 {
    /*@Override
    public CompoundTag getUpdateTag(/^? if >=26.4 {^//^HolderGetter^//^?} else {^/HolderLookup/^?}^/.Provider registries) {
        return saveWithoutMetadata(registries);
    }
    *///?} else {
    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
    //?}

    //? if forge {
    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER && this instanceof WorldlyContainer inventory) {
            if (side == null) {
                if (!unsidedItemHandler.isPresent()) {
                    unsidedItemHandler = LazyOptional.of(() -> new InvWrapper(inventory));
                }
                return unsidedItemHandler.cast();
            }
            return sidedItemHandlers.computeIfAbsent(side,
                direction -> LazyOptional.of(() -> new SidedInvWrapper(inventory, direction))).cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        unsidedItemHandler.invalidate();
        unsidedItemHandler = LazyOptional.empty();
        sidedItemHandlers.values().forEach(LazyOptional::invalidate);
        sidedItemHandlers.clear();
    }
    //?} else {
    /*public static void attach(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> BuiltInRegistries.BLOCK_ENTITY_TYPE.entrySet().forEach(entry -> {
            if (ACRef.of(entry.getKey()).getNamespace().equals(ModInfo.MOD_ID)) {
                event.registerBlockEntity(Capabilities./^? if >=26.1 {^//^Item^//^?} else {^/ItemHandler/^?}^/.BLOCK, entry.getValue(), BlockEntityCompat::items);
            }
        }));
    }

    //? if >=26.1 {
    /^private static ResourceHandler<ItemResource> items(BlockEntity blockEntity, Direction side) {
        return blockEntity instanceof WorldlyContainer inventory ? new WorldlyContainerWrapper(inventory, side) : null;
    }
    ^///?} else {
    private static IItemHandler items(BlockEntity blockEntity, Direction side) {
        if (!(blockEntity instanceof WorldlyContainer inventory)) return null;
        return side == null ? new InvWrapper(inventory) : new SidedInvWrapper(inventory, side);
    }
    //?}
    *///?}
}
