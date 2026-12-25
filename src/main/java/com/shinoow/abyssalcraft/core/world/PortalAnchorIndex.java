package com.shinoow.abyssalcraft.core.world;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.SavedDataCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/** The open portal anchors of a dimension, so that travellers find them without loading chunks. */
public final class PortalAnchorIndex extends SavedDataCompat {

    private static final String DATA_NAME = "abyssalcraft_portal_anchors";

    private final Map<BlockPos, ResourceKey<Level>> destinations = new HashMap<>();

    public static PortalAnchorIndex get(ServerLevel level) {
        return SavedDataCompat.getOrCreate(level, DATA_NAME, PortalAnchorIndex::new);
    }

    public void add(BlockPos pos, ResourceKey<Level> destination) {
        if (!destination.equals(destinations.put(pos.immutable(), destination))) setDirty();
    }

    public void remove(BlockPos pos) {
        if (destinations.remove(pos) != null) setDirty();
    }

    /** The nearest anchor to {@code target} that leads to {@code destination}, or null if none is within {@code range}. */
    public BlockPos nearest(BlockPos target, ResourceKey<Level> destination, int range) {
        BlockPos nearest = null;
        double shortest = (double) range * range;
        for (Map.Entry<BlockPos, ResourceKey<Level>> anchor : destinations.entrySet()) {
            double x = anchor.getKey().getX() - target.getX();
            double z = anchor.getKey().getZ() - target.getZ();
            double distance = x * x + z * z;
            if (distance <= shortest && destination.equals(anchor.getValue())) {
                shortest = distance;
                nearest = anchor.getKey();
            }
        }
        return nearest;
    }

    @Override
    public void saveData(DataWriter out) {
        DataWriter.ListWriter anchors = out.list("Anchors");
        destinations.forEach((position, destination) -> {
            DataWriter anchor = anchors.add();
            anchor.putPos("Position", position);
            anchor.putString("Destination", ACRef.of(destination).toString());
        });
    }

    @Override
    public void loadData(DataReader in) {
        for (DataReader anchor : in.list("Anchors")) {
            ResourceLocation destination = ResourceLocation.tryParse(anchor.getString("Destination"));
            BlockPos position = anchor.getPos("Position");
            if (destination == null || position == null) continue;
            destinations.put(position, ResourceKey.create(Registries.DIMENSION, destination));
        }
    }
}
