package com.shinoow.abyssalcraft.content.world.portal;

import com.shinoow.abyssalcraft.content.creature.misc.DimensionPortal;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.world.DimensionData;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;
import com.shinoow.abyssalcraft.core.world.PortalAnchorIndex;
import com.shinoow.abyssalcraft.core.world.ReturnAnchor;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/** Keeps the portal above an open anchor in place. */
public final class PortalAnchorBlockEntity extends BlockEntityCompat implements ReturnAnchor, TickingBlockEntity {

    private static final int CHECK_INTERVAL = 20;
    private static final int WHITE = 0xFFFFFF;

    private ResourceKey<Level> destination;
    private UUID portal;

    public PortalAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(PortalBlocks.PORTAL_ANCHOR_BE.get(), pos, state);
    }

    /** Whether the anchor may lead to any dimension, not only to those next to its own. */
    public boolean isUnchained() {
        return ((PortalAnchorBlock) getBlockState().getBlock()).isUnchained();
    }

    public boolean isOpen() {
        return getBlockState().getValue(PortalAnchorBlock.ACTIVE);
    }

    @Override
    public boolean returnsTo(ResourceKey<Level> dimension) {
        return isOpen() && dimension.equals(destination);
    }

    /** The colour of the destination. */
    public int color() {
        return destination == null ? WHITE
            : DimensionDataRegistry.instance().get(destination).map(DimensionData::color).orElse(WHITE) & WHITE;
    }

    /** Opens the anchor and its portal. */
    public void open(ResourceKey<Level> destination) {
        if (!(level instanceof ServerLevel server)) return;
        this.destination = destination;
        openPortal(server);
        PortalAnchorIndex.get(server).add(worldPosition, destination);
        setOpen(true);
    }

    /** Closes the anchor and its portal. */
    public void close() {
        if (level instanceof ServerLevel server) onBroken(server);
        setOpen(false);
    }

    /** Takes the portal away. */
    @Override
    protected void onBroken(ServerLevel server) {
        PortalAnchorIndex.get(server).remove(worldPosition);
        if (portal != null && server.getEntity(portal) instanceof DimensionPortal opened) opened.discard();
        portal = null;
    }

    private void setOpen(boolean open) {
        setChanged();
        level.setBlock(worldPosition, getBlockState().setValue(PortalAnchorBlock.ACTIVE, open), Block.UPDATE_ALL);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    private void openPortal(ServerLevel server) {
        DimensionPortal opened = DimensionPortal.open(MiscEntities.PORTAL.get(), server, worldPosition, destination);
        if (opened == null) return;
        opened.setAnchor(worldPosition, isUnchained());
        portal = opened.getUUID();
        setChanged();
    }

    @Override
    public void serverTick() {
        if (isOpen() && level instanceof ServerLevel server && server.getGameTime() % CHECK_INTERVAL == 0) check(server);
    }

    private void check(ServerLevel server) {
        if (destination == null) {
            close();
            return;
        }
        // Entities load after their chunk. Without them, the portal only seems to be gone.
        if (!LevelCompat.areEntitiesLoaded(server, worldPosition)) return;
        if (portal == null || !(server.getEntity(portal) instanceof DimensionPortal opened)
            || !opened.isAnchoredAt(worldPosition)) openPortal(server);
    }

    @Override
    protected void saveData(DataWriter out) {
        if (destination != null) out.putString("Destination", ACRef.of(destination).toString());
        out.putUuid("Portal", portal);
    }

    @Override
    protected void loadData(DataReader in) {
        destination = DimensionDataRegistry.instance().parse(in.getString("Destination")).orElse(null);
        portal = in.getUuid("Portal");
    }
}
