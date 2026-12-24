package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;

/** The blocks that belong to structures. */
public final class StructureContent {

    private StructureContent() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);

    public static final Supplier<CrateBlock> CRATE = BLOCKS.register("crate", () ->
        new CrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(3.0F, 6.0F).sound(SoundType.WOOD)));
    public static final Supplier<SealingLockBlock> SEALING_LOCK = BLOCKS.register("sealing_lock", () ->
        new SealingLockBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.5F, 20.0F).requiresCorrectToolForDrops()
            .sound(SoundType.STONE).noOcclusion()));
    public static final Supplier<DreadAltarBlock> DREAD_ALTAR_BOTTOM = dreadAltar("dread_altar_bottom", false);
    public static final Supplier<DreadAltarBlock> DREAD_ALTAR_TOP = dreadAltar("dread_altar_top", true);
    public static final Supplier<HouseBlock> HOUSE = BLOCKS.register("house", () ->
        new HouseBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion()));

    public static final Supplier<BlockEntityType<CrateBlockEntity>> CRATE_BE =
        BLOCK_ENTITIES.register("crate", () -> BlockEntityType.Builder
            .of(CrateBlockEntity::new, CRATE.get()).build(null));
    /** The creatures of a structure wait in blocks that nobody can see, touch or break. */
    public static final Map<Encounter, Supplier<EncounterSpawnerBlock>> ENCOUNTER_SPAWNERS = encounterSpawners();
    public static final Supplier<BlockEntityType<EncounterSpawnerBlockEntity>> ENCOUNTER_SPAWNER_BE =
        BLOCK_ENTITIES.register("encounter_spawner", () -> BlockEntityType.Builder.of(EncounterSpawnerBlockEntity::new,
            ENCOUNTER_SPAWNERS.values().stream().map(Supplier::get).toArray(Block[]::new)).build(null));

    static {
        ITEMS.register("crate", () -> new BlockItem(CRATE.get(), new Item.Properties()));
        ITEMS.register("sealing_lock", () -> new BlockItem(SEALING_LOCK.get(), new Item.Properties()));
        ITEMS.register("dread_altar_bottom", () -> new BlockItem(DREAD_ALTAR_BOTTOM.get(), new Item.Properties()));
        ITEMS.register("dread_altar_top", () -> new BlockItem(DREAD_ALTAR_TOP.get(), new Item.Properties()));
        ITEMS.register("house", () -> new BlockItem(HOUSE.get(), new Item.Properties()));
    }

    private static Supplier<DreadAltarBlock> dreadAltar(String name, boolean top) {
        return BLOCKS.register(name, () -> {
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(30.0F, 300.0F)
                .requiresCorrectToolForDrops().sound(SoundType.STONE);
            return new DreadAltarBlock(top ? properties.noOcclusion() : properties, top);
        });
    }

    private static Map<Encounter, Supplier<EncounterSpawnerBlock>> encounterSpawners() {
        Map<Encounter, Supplier<EncounterSpawnerBlock>> blocks = new EnumMap<>(Encounter.class);
        for (Encounter encounter : Encounter.values()) {
            // Solid, although nothing collides with it: water would wash it away otherwise.
            blocks.put(encounter, BLOCKS.register(encounter.block(), () -> new EncounterSpawnerBlock(BlockBehaviour.Properties.of()
                .strength(-1.0F, 3600000.0F).noCollission().forceSolidOn().noLootTable().pushReaction(PushReaction.BLOCK), encounter)));
        }
        return Collections.unmodifiableMap(blocks);
    }
}
