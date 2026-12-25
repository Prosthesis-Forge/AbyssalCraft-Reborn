package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

import java.util.Optional;
import java.util.function.Supplier;

//? if >=26.4 {
/*import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
*///?} else {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}

/** Spreads a structure over the world. {@code /locate} searches the squares given by {@link #spacing}. */
public abstract class SpreadCompat extends RandomSpreadStructurePlacement {

    //? if >=26.4 {
    /*public static final ModRegistrar<MapCodec<? extends StructurePlacement>> PLACEMENTS =
        ModRegistrar.of(Registries.STRUCTURE_PLACEMENT, ModInfo.MOD_ID);
    *///?} else {
    public static final ModRegistrar<StructurePlacementType<?>> PLACEMENTS =
        ModRegistrar.of(Registries.STRUCTURE_PLACEMENT, ModInfo.MOD_ID);
    //?}

    /** A registered kind of spread. */
    public record Kind(Supplier</*? if >=26.4 {*//*MapCodec<? extends StructurePlacement>*//*?} else {*/StructurePlacementType<?>/*?}*/> type) {}

    protected SpreadCompat(int salt, Optional<ExclusionZone> exclusionZone) {
        super(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0F, salt, exclusionZone, 2, 1, RandomSpreadType.LINEAR);
    }

    public static <S extends SpreadCompat> Kind register(String name, MapCodec<S> codec) {
        //? if >=26.4 {
        /*return new Kind(PLACEMENTS.register(name, () -> codec));
        *///?} else if >=1.21 {
        /*return new Kind(PLACEMENTS.register(name, () -> (StructurePlacementType<S>) () -> codec));
        *///?} else {
        return new Kind(PLACEMENTS.register(name, () -> (StructurePlacementType<S>) codec::codec));
        //?}
    }

    protected abstract Kind kind();

    //? if >=26.4 {
    /*/^* The parent class names its own codec, although the game asks for any placement's. ^/
    @Override
    @SuppressWarnings("unchecked")
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return (MapCodec<RandomSpreadStructurePlacement>) kind().type().get();
    }
    *///?} else {
    @Override
    public StructurePlacementType<?> type() {
        return kind().type().get();
    }
    //?}
}
