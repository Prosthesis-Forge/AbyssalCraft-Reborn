package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/** The blocks that belong to structures. */
public final class StructureContent {

    private StructureContent() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);

    public static final Supplier<CrateBlock> CRATE = BLOCKS.register("crate", () ->
        new CrateBlock(BlockFactory.properties().mapColor(MapColor.WOOD).strength(3.0F, 6.0F).sound(SoundType.WOOD)));
    public static final Supplier<SealingLockBlock> SEALING_LOCK = BLOCKS.register("sealing_lock", () ->
        new SealingLockBlock(BlockFactory.properties().mapColor(MapColor.COLOR_RED).strength(2.5F, 20.0F).requiresCorrectToolForDrops()
            .sound(SoundType.STONE).noOcclusion()));
    public static final Supplier<DreadAltarBlock> DREAD_ALTAR_BOTTOM = dreadAltar("dread_altar_bottom", false);
    public static final Supplier<DreadAltarBlock> DREAD_ALTAR_TOP = dreadAltar("dread_altar_top", true);
    public static final Supplier<HouseBlock> HOUSE = BLOCKS.register("house", () ->
        new HouseBlock(BlockFactory.properties().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion()));

    public static final Supplier<BlockEntityType<CrateBlockEntity>> CRATE_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "crate",
            CrateBlockEntity::new, CRATE);
    /** The creatures of a structure wait in blocks that nobody can see, touch or break. */
    public static final Map<Encounter, Supplier<EncounterSpawnerBlock>> ENCOUNTER_SPAWNERS = encounterSpawners();
    public static final Supplier<BlockEntityType<EncounterSpawnerBlockEntity>> ENCOUNTER_SPAWNER_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "encounter_spawner",
            EncounterSpawnerBlockEntity::new, ENCOUNTER_SPAWNERS.values());

    static {
        ITEMS.register("crate", () -> new BlockItem(CRATE.get(), ItemCompat.properties()));
        ITEMS.register("sealing_lock", () -> new BlockItem(SEALING_LOCK.get(), ItemCompat.properties()));
        ITEMS.register("dread_altar_bottom", () -> new BlockItem(DREAD_ALTAR_BOTTOM.get(), ItemCompat.properties()));
        ITEMS.register("dread_altar_top", () -> new BlockItem(DREAD_ALTAR_TOP.get(), ItemCompat.properties()));
        ITEMS.register("house", () -> new BlockItem(HOUSE.get(), ItemCompat.properties()));
    }

    private static Supplier<DreadAltarBlock> dreadAltar(String name, boolean top) {
        return BLOCKS.register(name, () -> {
            BlockBehaviour.Properties properties = BlockFactory.properties().mapColor(MapColor.COLOR_RED).strength(30.0F, 300.0F)
                .requiresCorrectToolForDrops().sound(SoundType.STONE);
            return new DreadAltarBlock(top ? properties.noOcclusion() : properties, top);
        });
    }

    private static Map<Encounter, Supplier<EncounterSpawnerBlock>> encounterSpawners() {
        Map<Encounter, Supplier<EncounterSpawnerBlock>> blocks = new EnumMap<>(Encounter.class);
        for (Encounter encounter : Encounter.values()) {
            // Solid, although nothing collides with it: water would wash it away otherwise.
            blocks.put(encounter, BLOCKS.register(encounter.block(), () -> new EncounterSpawnerBlock(BlockFactory.properties()
                .strength(-1.0F, 3600000.0F).noCollission().forceSolidOn().noLootTable().pushReaction(PushReaction.BLOCK), encounter)));
        }
        return Collections.unmodifiableMap(blocks);
    }
}
