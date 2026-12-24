package com.shinoow.abyssalcraft.platform.block;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.WorldlyContainer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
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

    //? if >=1.21 {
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

    protected abstract void saveData(DataWriter out);

    protected abstract void loadData(DataReader in);

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21 {
    /*@Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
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
            if (entry.getKey().location().getNamespace().equals(ModInfo.MOD_ID)) {
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, entry.getValue(), BlockEntityCompat::items);
            }
        }));
    }

    private static IItemHandler items(BlockEntity blockEntity, Direction side) {
        if (!(blockEntity instanceof WorldlyContainer inventory)) return null;
        return side == null ? new InvWrapper(inventory) : new SidedInvWrapper(inventory, side);
    }
    *///?}
}
