package com.shinoow.abyssalcraft.content.world.structure;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/** The structures that are made of templates, with the rule that finds a place for each. */
public enum StructureKind implements StringRepresentable {
    GRAVEYARD("graveyard", Graveyards::find),
    ABYSSAL_RUINS("abyssal_ruins", AbyssalRuins::find),
    ABYSSAL_STRONGHOLD("abyssal_stronghold", AbyssalStronghold::find),
    /** The shrines and ritual grounds of the vanilla biomes. */
    DARK_SHRINE("dark_shrine", DarklandsRuins::findInVanillaBiomes),
    DARKLANDS_RUINS("darklands_ruins", DarklandsRuins::findInDarklands),
    SHOGGOTH_LAIR("shoggoth_lair", ShoggothLairs::find),
    OMOTHOL_CITY("omothol_city", OmotholBuildings::findCity),
    OMOTHOL_TEMPLE("omothol_temple", OmotholBuildings::findTemple),
    OMOTHOL_TOWER("omothol_tower", OmotholBuildings::findTower),
    OMOTHOL_STORAGE("omothol_storage", OmotholBuildings::findStorage),
    DREADLANDS_MINE("dreadlands_mine", DreadlandsMine::find),
    CHAGAROTH_LAIR("chagaroth_lair", ChagarothLair::find),
    JZAHAR_TEMPLE("jzahar_temple", JzaharTemple::find);

    public static final Codec<StructureKind> CODEC = StringRepresentable.fromEnum(StructureKind::values);

    private final String name;
    private final StructureSite.Finder finder;

    StructureKind(String name, StructureSite.Finder finder) {
        this.name = name;
        this.finder = finder;
    }

    StructureSite.Finder finder() {
        return finder;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
