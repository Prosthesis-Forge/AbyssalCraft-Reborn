package com.shinoow.abyssalcraft.content.world.structure;

import com.mojang.serialization.Codec;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.platform.ACRef;

/** The structures of the mod, with the block that fills unknown markers and the loot of their containers. */
public enum StructureKind implements StringRepresentable {
    GRAVEYARD("graveyard", "abyssalcraft:darkstone_brick", "graveyard"),
    ABYRUIN("abyruin", "abyssalcraft:abyssal_stone_brick", "abyruin"),
    DARK_SHRINE("dark_shrine", "abyssalcraft:darkstone_brick", "dark_shrine"),
    /** The smaller Darklands structures, which have their own chance apart from the shrines. */
    DARK_RITUAL_GROUNDS("dark_ritual_grounds", "abyssalcraft:darkstone_brick", "dark_shrine"),
    SHOGGOTH_PIT("shoggoth_pit", "abyssalcraft:monolith_stone", "graveyard"),
    /** The same pits in rivers, with their own chance. */
    SHOGGOTH_PIT_RIVER("shoggoth_pit_river", "abyssalcraft:monolith_stone", "graveyard"),
    OMOTHOL_CITY("omothol_city", "abyssalcraft:omothol_stone", "omothol/house"),
    OMOTHOL_TEMPLE("omothol_temple", "abyssalcraft:omothol_stone", "omothol/house"),
    OMOTHOL_TOWER("omothol_tower", "abyssalcraft:omothol_stone", "omothol/house"),
    OMOTHOL_STORAGE("omothol_storage", "abyssalcraft:omothol_stone", "omothol/storage_junk"),
    ETHAXIUM_HOUSE("ethaxium_house", "abyssalcraft:ethaxium_bricks", "omothol/house"),
    CHAGAROTH_LAIR("chagaroth_lair", "abyssalcraft:dreadstone_brick", "chagaroth_lair"),
    JZAHAR_TEMPLE("jzahar_temple", "abyssalcraft:dark_ethaxium_brick", "omothol/house");

    public static final Codec<StructureKind> CODEC = StringRepresentable.fromEnum(StructureKind::values);

    private final String serializedName;
    private final ResourceLocation blockId;
    private final ResourceLocation lootTable;

    StructureKind(String serializedName, String blockId, String lootName) {
        this.serializedName = serializedName;
        this.blockId = ACRef.parse(blockId);
        this.lootTable = ACRef.id("chests/" + lootName);
    }

    /** The primary building block (resolved lazily against the frozen block registry). */
    public BlockState block() {
        return BuiltInRegistries.BLOCK.get(blockId).defaultBlockState();
    }

    /** The chest loot table id ({@code abyssalcraft:chests/<name>}). */
    public ResourceLocation lootTable() {
        return lootTable;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
