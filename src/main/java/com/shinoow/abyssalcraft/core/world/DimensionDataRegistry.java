package com.shinoow.abyssalcraft.core.world;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/** The dimensions that portals lead to, and the routes between them. */
public final class DimensionDataRegistry {

    public static final int HIGHEST_TIER = 3;

    private static final DimensionDataRegistry INSTANCE = new DimensionDataRegistry(
        () -> dimension(ACConfig.startDimension.get()).orElse(Level.OVERWORLD), DimensionDataRegistry::configuredColor,
        () -> ACConfig.vanilla_handling.get());

    private final Map<ResourceKey<Level>, DimensionData> dimensions = new LinkedHashMap<>();
    private final Supplier<ResourceKey<Level>> startDimension;
    private final IntSupplier foreignColor;
    private final BooleanSupplier vanillaPortals;

    /**
     * @param startDimension where the way to the Abyssal Wasteland begins
     * @param foreignColor   the colour of portals to a start dimension of another mod
     * @param vanillaPortals whether portals also lead to the Nether and the End
     */
    public DimensionDataRegistry(Supplier<ResourceKey<Level>> startDimension, IntSupplier foreignColor,
                                 BooleanSupplier vanillaPortals) {
        this.startDimension = startDimension;
        this.foreignColor = foreignColor;
        this.vanillaPortals = vanillaPortals;
        registerDefaults();
    }

    public static DimensionDataRegistry instance() {
        return INSTANCE;
    }

    public void register(DimensionData data) {
        dimensions.put(data.dimension(), data);
    }

    public Optional<DimensionData> get(ResourceKey<Level> dimension) {
        DimensionData data = dimensions.get(dimension);
        if (data != null) return isOpen(dimension) ? Optional.of(data) : Optional.empty();
        return dimension.equals(startDimension.get()) ? Optional.of(foreignStart(dimension)) : Optional.empty();
    }

    /** Every dimension that portals lead to, in the order in which keys and staffs offer them. */
    public List<DimensionData> values() {
        List<DimensionData> values = new ArrayList<>(dimensions.size() + 1);
        for (DimensionData data : dimensions.values()) {
            if (isOpen(data.dimension())) values.add(data);
        }
        ResourceKey<Level> start = startDimension.get();
        if (!dimensions.containsKey(start)) values.add(foreignStart(start));
        return values;
    }

    /** Every dimension that portals lead to, but this one. */
    public List<DimensionData> others(ResourceKey<Level> dimension) {
        return values().stream().filter(data -> !data.dimension().equals(dimension)).toList();
    }

    /** The book that reading and knowledge need in this dimension. */
    public OptionalInt requiredBookType(ResourceKey<Level> dimension) {
        return bookType(dimension, DimensionData::minimumBookType);
    }

    /** The book that forms ritual altars in this dimension. */
    public OptionalInt ritualBookType(ResourceKey<Level> dimension) {
        return bookType(dimension, DimensionData::ritualBookType);
    }

    private OptionalInt bookType(ResourceKey<Level> dimension, ToIntFunction<DimensionData> type) {
        ComplexConfig.DimensionBookMapping configured = ComplexConfig.dimensionBookTypeMappings().get(ACRef.of(dimension));
        if (configured != null) return OptionalInt.of(configured.bookType());
        return get(dimension).map(data -> OptionalInt.of(type.applyAsInt(data))).orElseGet(OptionalInt::empty);
    }

    /** The dimension with this id, if portals lead there. */
    public Optional<ResourceKey<Level>> parse(String id) {
        return dimension(id).filter(dimension -> get(dimension).isPresent());
    }

    /** Whether a key of this tier opens the way between two dimensions. */
    public boolean isConnected(ResourceKey<Level> from, ResourceKey<Level> to, int tier) {
        DimensionData start = get(from).orElse(null);
        DimensionData end = get(to).orElse(null);
        return start != null && end != null && isConnected(start, end, tier);
    }

    /** The dimensions that a key of this tier reaches from here. */
    public List<DimensionData> reachableFrom(ResourceKey<Level> from, int tier) {
        DimensionData start = get(from).orElse(null);
        if (start == null) return List.of();
        return values().stream().filter(end -> isConnected(start, end, tier)).toList();
    }

    private boolean isConnected(DimensionData from, DimensionData to, int tier) {
        if (from.minimumGatewayTier() > tier || to.minimumGatewayTier() > tier) return false;
        return from.isConnectedTo(to.dimension()) && to.isConnectedTo(from.dimension())
            || isFirstRoute(from, to) || isFirstRoute(to, from);
    }

    private boolean isFirstRoute(DimensionData from, DimensionData to) {
        return to.dimension() == ACDimensions.ABYSSAL_WASTELAND && from.dimension().equals(startDimension.get());
    }

    private boolean isOpen(ResourceKey<Level> dimension) {
        return dimension != Level.NETHER && dimension != Level.END || vanillaPortals.getAsBoolean()
            || dimension.equals(startDimension.get());
    }

    private DimensionData foreignStart(ResourceKey<Level> dimension) {
        return DimensionData.builder(dimension, Util.makeDescriptionId("dimension", ACRef.of(dimension)),
            foreignColor.getAsInt()).build();
    }

    private static int configuredColor() {
        int[] rgb = ComplexConfig.portalColor();
        return 0xFF000000 | rgb[0] << 16 | rgb[1] << 8 | rgb[2];
    }

    private static Optional<ResourceKey<Level>> dimension(String id) {
        ResourceLocation location = id.isBlank() ? null : ResourceLocation.tryParse(id);
        return location == null ? Optional.empty() : Optional.of(ResourceKey.create(Registries.DIMENSION, location));
    }

    private void registerDefaults() {
        register(DimensionData.builder(ACDimensions.ABYSSAL_WASTELAND,
                "dimension.abyssalcraft.abyssal_wasteland", 0xFF00FF00)
            .minimumBookType(1)
            .connectedTo(ACDimensions.DREADLANDS)
            .portalMob(ACRef.id("abyssalzombie"))
            .stone(ACRef.id("abyssal_stone"))
            .build());
        register(DimensionData.builder(ACDimensions.DREADLANDS,
                "dimension.abyssalcraft.dreadlands", 0xFFFF0000)
            .minimumGatewayTier(1)
            .minimumBookType(2)
            .connectedTo(ACDimensions.ABYSSAL_WASTELAND, ACDimensions.OMOTHOL)
            .portalMob(ACRef.id("dreadling"))
            .stone(ACRef.id("dreadstone"))
            .build());
        register(DimensionData.builder(ACDimensions.OMOTHOL,
                "dimension.abyssalcraft.omothol", 0xFF00FFFF)
            .minimumGatewayTier(2)
            .minimumBookType(3)
            .connectedTo(ACDimensions.DREADLANDS, ACDimensions.DARK_REALM)
            .portalMob(ACRef.id("jzaharminion"))
            .overlay(ACRef.id("textures/model/omothol_portal.png"))
            .stone(ACRef.id("omothol_stone"))
            .build());
        register(DimensionData.builder(ACDimensions.DARK_REALM,
                "dimension.abyssalcraft.dark_realm", 0xFF000000)
            .minimumGatewayTier(2)
            .minimumBookType(4)
            .ritualBookType(0)
            .connectedTo(ACDimensions.OMOTHOL)
            .portalMob(ACRef.id("shadowmonster"))
            .stone(ACRef.id("darkstone"))
            .build());
        register(DimensionData.builder(Level.OVERWORLD, "dimension.minecraft.overworld", 0xFF0000FF)
            .connectedTo(Level.NETHER, Level.END)
            .build());
        register(DimensionData.builder(Level.NETHER, "dimension.minecraft.the_nether", 0xFFFC5700)
            .connectedTo(Level.OVERWORLD)
            .portalMob(ACRef.vanilla("zombified_piglin"))
            .stone(ACRef.vanilla("netherrack"))
            .build());
        register(DimensionData.builder(Level.END, "dimension.minecraft.the_end", 0xFFCC00FA)
            .connectedTo(Level.OVERWORLD)
            .stone(ACRef.vanilla("end_stone"))
            .build());
    }
}
