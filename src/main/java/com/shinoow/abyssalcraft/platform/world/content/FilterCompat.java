package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;

import java.util.function.Supplier;

//? if >=26.4 {
/*import net.minecraft.world.level.levelgen.placement.PlacementModifier;
*///?} else {
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
//?}

/** Decides in a placement whether the feature may generate in a dimension. */
public abstract class FilterCompat /*? if >=26.4 {*//*implements*//*?} else {*/extends/*?}*/ PlacementFilter {

    //? if >=26.4 {
    /*public static final ModRegistrar<MapCodec<? extends PlacementModifier>> MODIFIERS =
        ModRegistrar.of(Registries.PLACEMENT_MODIFIER_TYPE, ModInfo.MOD_ID);
    *///?} else {
    public static final ModRegistrar<PlacementModifierType<?>> MODIFIERS =
        ModRegistrar.of(Registries.PLACEMENT_MODIFIER_TYPE, ModInfo.MOD_ID);
    //?}

    /** A registered kind of filter. */
    public record Kind(Supplier</*? if >=26.4 {*//*MapCodec<? extends PlacementModifier>*//*?} else {*/PlacementModifierType<?>/*?}*/> type) {}

    public static <F extends FilterCompat> Kind register(String name, MapCodec<F> codec) {
        //? if >=26.4 {
        /*return new Kind(MODIFIERS.register(name, () -> codec));
        *///?} else if >=1.21 {
        /*return new Kind(MODIFIERS.register(name, () -> (PlacementModifierType<F>) () -> codec));
        *///?} else {
        return new Kind(MODIFIERS.register(name, () -> (PlacementModifierType<F>) codec::codec));
        //?}
    }

    protected abstract Kind kind();

    protected abstract boolean allows(Level dimension);

    @Override
    /*? if >=26.4 {*//*public*//*?} else {*/protected/*?}*/ boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return allows(context./*? if >=26.4 {*//*level()*//*?} else {*/getLevel()/*?}*/.getLevel());
    }

    //? if >=26.4 {
    /*@Override
    @SuppressWarnings("unchecked")
    public MapCodec<? extends PlacementFilter> codec() {
        return (MapCodec<? extends PlacementFilter>) kind().type().get();
    }
    *///?} else {
    @Override
    public PlacementModifierType<?> type() {
        return kind().type().get();
    }
    //?}
}
