package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.EnergyBlockKind;
import com.shinoow.abyssalcraft.core.energy.EnergyTier;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

/** The blocks and block entities of the energy network. */
public final class EnergyBlocks {

    private EnergyBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS =
        ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    public static final List<Supplier<Block>> DEITY_STATUES = Stream.of(DeityType.values())
        .map(deity -> registerBlock(deityStatueId(deity), () -> new DeityStatueBlock(
            BlockFactory.properties().mapColor(MapColor.STONE).strength(6.0F, 12.0F).requiresCorrectToolForDrops().noOcclusion(), deity)))
        .toList();

    public static final Supplier<BlockEntityType<DeityStatueBlockEntity>> DEITY_STATUE_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "deity_statue",
            DeityStatueBlockEntity::new, DEITY_STATUES);

    public static final List<Supplier<Block>> ENERGY_COLLECTORS = Stream.of(EnergyTier.values())
        .map(tier -> registerEnergyBlock(EnergyBlockKind.COLLECTOR.id(tier),
            () -> new EnergyCollectorBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(3.0F, 12.0F).requiresCorrectToolForDrops().noOcclusion(), tier)))
        .toList();

    public static final Supplier<BlockEntityType<EnergyCollectorBlockEntity>> ENERGY_COLLECTOR_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "energy_collector",
            EnergyCollectorBlockEntity::new, ENERGY_COLLECTORS);

    public static final List<Supplier<Block>> ENERGY_CONTAINERS = Stream.of(EnergyTier.values())
        .map(tier -> registerEnergyBlock(EnergyBlockKind.CONTAINER.id(tier),
            () -> new EnergyContainerBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(6.0F, 12.0F).requiresCorrectToolForDrops().noOcclusion(), tier)))
        .toList();

    public static final Supplier<BlockEntityType<EnergyContainerBlockEntity>> ENERGY_CONTAINER_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "energy_container",
            EnergyContainerBlockEntity::new, ENERGY_CONTAINERS);
    public static final Supplier<MenuType<EnergyContainerMenu>> ENERGY_CONTAINER_MENU =
        MENUS.register("energy_container", () -> MenuCompat.create(EnergyContainerMenu::new));

    public static final List<Supplier<Block>> ENERGY_PEDESTALS = Stream.of(EnergyTier.values())
        .map(tier -> registerEnergyBlock(EnergyBlockKind.PEDESTAL.id(tier),
            () -> new EnergyPedestalBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(6.0F, 12.0F).requiresCorrectToolForDrops().noOcclusion(), tier)))
        .toList();

    public static final Supplier<BlockEntityType<EnergyPedestalBlockEntity>> ENERGY_PEDESTAL_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "energy_pedestal",
            EnergyPedestalBlockEntity::new, ENERGY_PEDESTALS);

    public static final List<Supplier<Block>> ENERGY_RELAYS = Stream.of(EnergyTier.values())
        .map(tier -> registerEnergyBlock(EnergyBlockKind.RELAY.id(tier),
            () -> new EnergyRelayBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(6.0F, 12.0F).requiresCorrectToolForDrops().noOcclusion(), tier)))
        .toList();

    public static final Supplier<BlockEntityType<EnergyRelayBlockEntity>> ENERGY_RELAY_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "energy_relay",
            EnergyRelayBlockEntity::new, ENERGY_RELAYS);

    public static final List<Supplier<Block>> SACRIFICIAL_ALTARS = Stream.of(EnergyTier.values())
        .map(tier -> registerEnergyBlock(EnergyBlockKind.SACRIFICIAL_ALTAR.id(tier),
            () -> new SacrificialAltarBlock(BlockFactory.properties().mapColor(MapColor.STONE)
                .strength(6.0F, 12.0F).requiresCorrectToolForDrops().noOcclusion(), tier)))
        .toList();

    public static final Supplier<BlockEntityType<SacrificialAltarBlockEntity>> SACRIFICIAL_ALTAR_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "sacrificial_altar",
            SacrificialAltarBlockEntity::new, SACRIFICIAL_ALTARS);

    public static final Supplier<Block> ENERGY_DEPOSITIONER = registerEnergyBlock("energydepositioner", () ->
        new EnergyDepositionerBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(6.0F, 12.0F).requiresCorrectToolForDrops().noOcclusion()));

    public static final Supplier<BlockEntityType<EnergyDepositionerBlockEntity>> ENERGY_DEPOSITIONER_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "energy_depositioner",
            EnergyDepositionerBlockEntity::new, ENERGY_DEPOSITIONER);
    public static final Supplier<MenuType<EnergyDepositionerMenu>> ENERGY_DEPOSITIONER_MENU =
        MENUS.register("energy_depositioner", () -> MenuCompat.create(EnergyDepositionerMenu::new));

    public static final Supplier<Block> IDOL_OF_FADING = registerEnergyBlock("idol_of_fading", () ->
        new IdolOfFadingBlock(BlockFactory.properties().mapColor(MapColor.COLOR_BLACK).strength(1.0F, 18.0F).requiresCorrectToolForDrops()
            .lightLevel(state -> 8).noOcclusion()));

    public static final Supplier<BlockEntityType<IdolOfFadingBlockEntity>> IDOL_OF_FADING_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "idol_of_fading",
            IdolOfFadingBlockEntity::new, IDOL_OF_FADING);

    public static final Supplier<Block> MONOLITH_PILLAR = registerBlock("monolith_pillar", () ->
        new MonolithPillarBlock(BlockFactory.properties().mapColor(MapColor.COLOR_BLACK).strength(6.0F, 24.0F).requiresCorrectToolForDrops().noOcclusion()));

    public static final Supplier<Block> PLACE_OF_POWER_BASE = BLOCKS.register("multi_block", () ->
        new PlaceOfPowerBaseBlock(BlockFactory.properties().mapColor(MapColor.COLOR_BLACK).strength(6.0F, 24.0F).requiresCorrectToolForDrops()));

    public static final Supplier<BlockEntityType<PlaceOfPowerBaseBlockEntity>> PLACE_OF_POWER_BASE_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "multi_block",
            PlaceOfPowerBaseBlockEntity::new, PLACE_OF_POWER_BASE);

    private static Supplier<Block> registerBlock(String name, Supplier<? extends Block> block) {
        Supplier<Block> registered = BLOCKS.register(name, block);
        ITEMS.register(name, () -> new BlockItem(registered.get(), ItemCompat.properties()));
        return registered;
    }

    private static Supplier<Block> registerEnergyBlock(String name, Supplier<? extends Block> block) {
        Supplier<Block> registered = BLOCKS.register(name, block);
        ITEMS.register(name, () -> new EnergyBlockItem(registered.get(), ItemCompat.properties()));
        return registered;
    }

    private static String deityStatueId(DeityType deity) {
        return switch (deity) {
            case CTHULHU -> "cthulhu_statue";
            case HASTUR -> "hastur_statue";
            case JZAHAR -> "jzahar_statue";
            case AZATHOTH -> "azathoth_statue";
            case NYARLATHOTEP -> "nyarlathotep_statue";
            case SHUBNIGGURATH -> "shub_niggurath_statue";
            case YOGSOTHOTH -> "yog_sothoth_statue";
        };
    }
}
