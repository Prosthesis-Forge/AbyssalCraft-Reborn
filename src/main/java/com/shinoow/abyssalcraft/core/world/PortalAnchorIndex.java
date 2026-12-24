package com.shinoow.abyssalcraft.core.world;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.data.SavedDataCompat;

/** Persistent per-dimension index of active portal anchors. */
public final class PortalAnchorIndex extends SavedDataCompat {

    private static final String DATA_NAME = "abyssalcraft_portal_anchors";

    private final Map<Long, ResourceKey<Level>> destinations = new LinkedHashMap<>();

    public static PortalAnchorIndex get(ServerLevel level) {
        return SavedDataCompat.getOrCreate(level, DATA_NAME, PortalAnchorIndex::new);
    }

    public void register(BlockPos pos, ResourceKey<Level> destination) {
        ResourceKey<Level> previous = destinations.put(pos.asLong(), destination);
        if (!destination.equals(previous)) setDirty();
    }

    public void unregister(BlockPos pos) {
        if (destinations.remove(pos.asLong()) != null) setDirty();
    }

    /** Find the nearest active anchor whose portal returns to {@code sourceDimension}. */
    public Optional<BlockPos> findNearestReturnAnchor(ServerLevel level,
                                                       ResourceKey<Level> sourceDimension,
                                                       double targetX,
                                                       double targetZ) {
        List<Long> candidates = destinations.entrySet().stream()
            .filter(entry -> entry.getValue().equals(sourceDimension))
            .map(Map.Entry::getKey)
            .sorted(Comparator.comparingDouble(packed -> horizontalDistance(BlockPos.of(packed), targetX, targetZ)))
            .toList();
        List<Long> stale = new ArrayList<>();
        for (long packed : candidates) {
            BlockPos pos = BlockPos.of(packed);
            if (level.getBlockEntity(pos) instanceof ReturnAnchor anchor && anchor.returnsTo(sourceDimension)) {
                removeStale(stale);
                return Optional.of(pos);
            }
            stale.add(packed);
        }
        removeStale(stale);
        return Optional.empty();
    }

    private static double horizontalDistance(BlockPos pos, double x, double z) {
        double dx = pos.getX() + 0.5D - x;
        double dz = pos.getZ() + 0.5D - z;
        return dx * dx + dz * dz;
    }

    private void removeStale(List<Long> stale) {
        if (!stale.isEmpty()) {
            stale.forEach(destinations::remove);
            setDirty();
        }
    }

    @Override
    public void saveData(DataWriter out) {
        DataWriter.ListWriter anchors = out.list("Anchors");
        destinations.forEach((position, destination) -> {
            DataWriter anchor = anchors.add();
            anchor.putLong("Position", position);
            anchor.putString("Destination", destination.location().toString());
        });
    }

    @Override
    public void loadData(DataReader in) {
        for (DataReader anchor : in.list("Anchors")) {
            ResourceLocation destination = ResourceLocation.tryParse(anchor.getString("Destination"));
            if (destination == null) continue;
            destinations.put(anchor.getLong("Position", 0L), ResourceKey.create(Registries.DIMENSION, destination));
        }
    }
}
