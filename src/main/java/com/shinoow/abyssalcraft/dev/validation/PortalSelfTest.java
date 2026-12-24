package com.shinoow.abyssalcraft.dev.validation;

import java.util.Arrays;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.core.world.DimensionData;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;
import com.shinoow.abyssalcraft.platform.ACRef;

/** Checks the routes between the dimensions against docs/dimensions.md. */
public final class PortalSelfTest {

    private static final ResourceKey<Level> FOREIGN = ResourceKey.create(Registries.DIMENSION, ACRef.parse("othermod:island"));

    private PortalSelfTest() {}

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        DimensionDataRegistry all = new DimensionDataRegistry(() -> Level.OVERWORLD, () -> 0, () -> true);
        requireRoutes(all, Level.OVERWORLD, 0, ACDimensions.ABYSSAL_WASTELAND, Level.NETHER, Level.END);
        requireRoutes(all, ACDimensions.ABYSSAL_WASTELAND, 0, Level.OVERWORLD);
        requireRoutes(all, ACDimensions.ABYSSAL_WASTELAND, 1, ACDimensions.DREADLANDS, Level.OVERWORLD);
        requireRoutes(all, ACDimensions.DREADLANDS, 0);
        requireRoutes(all, ACDimensions.DREADLANDS, 1, ACDimensions.ABYSSAL_WASTELAND);
        requireRoutes(all, ACDimensions.DREADLANDS, 2, ACDimensions.ABYSSAL_WASTELAND, ACDimensions.OMOTHOL);
        requireRoutes(all, ACDimensions.OMOTHOL, 2, ACDimensions.DREADLANDS, ACDimensions.DARK_REALM);
        requireRoutes(all, ACDimensions.DARK_REALM, 3, ACDimensions.OMOTHOL);
        requireRoutes(all, Level.NETHER, 3, Level.OVERWORLD);
        require(all.values().size() == 7 && all.others(Level.END).size() == 6, "a dimension is missing");

        DimensionDataRegistry own = new DimensionDataRegistry(() -> Level.OVERWORLD, () -> 0, () -> false);
        requireRoutes(own, Level.OVERWORLD, 3, ACDimensions.ABYSSAL_WASTELAND);
        require(own.values().size() == 5 && own.parse("minecraft:the_nether").isEmpty(), "portals lead to the Nether");
        require(own.parse("not a dimension").isEmpty() && own.parse("").isEmpty(), "a wrong id is a dimension");

        DimensionDataRegistry foreign = new DimensionDataRegistry(() -> FOREIGN, () -> 0, () -> false);
        requireRoutes(foreign, FOREIGN, 0, ACDimensions.ABYSSAL_WASTELAND);
        requireRoutes(foreign, ACDimensions.ABYSSAL_WASTELAND, 0, FOREIGN);
        requireRoutes(foreign, Level.OVERWORLD, 3);

        requireBooks(all, Level.OVERWORLD, 0, 0);
        requireBooks(all, ACDimensions.ABYSSAL_WASTELAND, 1, 1);
        requireBooks(all, ACDimensions.DREADLANDS, 2, 2);
        requireBooks(all, ACDimensions.OMOTHOL, 3, 3);
        requireBooks(all, ACDimensions.DARK_REALM, 4, 0);
        require(all.get(ACDimensions.OMOTHOL).orElseThrow().overlay().isPresent(), "portals to Omothol have no overlay");
        System.out.println("RR_PORTAL_SELF_TEST_OK");
    }

    @SafeVarargs
    private static void requireRoutes(DimensionDataRegistry registry, ResourceKey<Level> from, int tier, ResourceKey<Level>... expected) {
        List<ResourceKey<Level>> found = registry.reachableFrom(from, tier).stream().map(DimensionData::dimension).toList();
        require(found.equals(Arrays.asList(expected)),
            "a key of tier " + tier + " leads from " + from.location() + " to " + found.stream().map(ResourceKey::location).toList());
    }

    private static void requireBooks(DimensionDataRegistry registry, ResourceKey<Level> dimension, int knowledge, int ritual) {
        DimensionData data = registry.get(dimension).orElseThrow();
        require(data.minimumBookType() == knowledge && data.ritualBookType() == ritual, dimension.location() + " needs other books");
    }

    private static void require(boolean condition, String problem) {
        if (!condition) throw new IllegalStateException("RR_PORTAL_SELF_TEST_FAIL " + problem);
    }
}
