package com.shinoow.abyssalcraft.content.energy.place;

import java.util.List;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.PlaceOfPowerBaseBlockEntity;
import com.shinoow.abyssalcraft.content.knowledge.NecronomiconActions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** The table of the Places of Power. */
public final class PlacesOfPower {

    public static final PlaceOfPower BASIC = new PlaceOfPower("basic", 2, List.of(
        List.of("MMM", "MMM", "MMM"),
        List.of("PMP", "MMM", "PMP"),
        List.of(" S ", "S*S", " S ")));
    public static final PlaceOfPower TOTEM_POLE = new PlaceOfPower("totempole", 3, List.of(
        List.of("*"), List.of("S"), List.of("S"), List.of("S")));
    public static final PlaceOfPower ARCHWAY = new PlaceOfPower("archway", 1, List.of(
        List.of("W * W"), List.of("W S W"), List.of("W   W"), List.of("/7-F\\"), List.of("_____")));
    public static final List<PlaceOfPower> ALL = List.of(BASIC, TOTEM_POLE, ARCHWAY);

    private PlacesOfPower() {}

    /** Lets every Necronomicon form them. */
    public static void bootstrap() {
        NecronomiconActions.register("place_of_power",
            (player, level, pos, book) -> level.getBlockState(pos).is(BaseBlocks.MONOLITH_STONE.get()) && find(level, pos) != null,
            (player, level, pos, book, hand) -> form(level, pos, find(level, pos)));
    }

    /** The place of this id, or null. */
    public static PlaceOfPower get(String id) {
        return ALL.stream().filter(place -> place.id().equals(id)).findFirst().orElse(null);
    }

    private static PlaceOfPower find(Level level, BlockPos pos) {
        return ALL.stream().filter(place -> place.stands(level, pos)).findFirst().orElse(null);
    }

    private static void form(Level level, BlockPos pos, PlaceOfPower place) {
        level.setBlockAndUpdate(pos, EnergyBlocks.PLACE_OF_POWER_BASE.get().defaultBlockState());
        if (level.getBlockEntity(pos) instanceof PlaceOfPowerBaseBlockEntity base) base.form(place);
    }
}
