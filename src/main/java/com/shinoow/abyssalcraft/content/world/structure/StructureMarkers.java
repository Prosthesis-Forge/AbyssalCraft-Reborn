package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.IdolOfFadingBlockEntity;
import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.content.world.feature.BranchedTree;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The places in a template that chance decides: data markers of structure blocks, named here. A marker may carry a
 * value after a colon.
 */
public final class StructureMarkers {

    private static final List<Supplier<Block>> DECORATIVE_STATUES = List.of(
        DecoBlocks.DECORATIVE_CTHULHU_STATUE, DecoBlocks.DECORATIVE_HASTUR_STATUE, DecoBlocks.DECORATIVE_JZAHAR_STATUE,
        DecoBlocks.DECORATIVE_AZATHOTH_STATUE, DecoBlocks.DECORATIVE_NYARLATHOTEP_STATUE,
        DecoBlocks.DECORATIVE_YOG_SOTHOTH_STATUE, DecoBlocks.DECORATIVE_SHUB_NIGGURATH_STATUE);

    private static final Map<String, Marker> MARKERS = Map.ofEntries(
        Map.entry("tombstone", StructureMarkers::tombstone),
        Map.entry("tree", StructureMarkers::tree),
        Map.entry("treasure", StructureMarkers::treasure),
        Map.entry("shrine_statue", StructureMarkers::shrineStatue),
        Map.entry("bookshelf", (spot, value) -> spot.either(Blocks.OAK_PLANKS, Blocks.BOOKSHELF)),
        Map.entry("enchanting_table", (spot, value) -> spot.either(Blocks.OBSIDIAN, Blocks.ENCHANTING_TABLE)),
        Map.entry("scion_grass", StructureMarkers::scionGrass),
        Map.entry("scion_tree", StructureMarkers::scionTree),
        Map.entry("statue", (spot, value) -> spot.facing(spot.pick(EnergyBlocks.DEITY_STATUES), value)),
        Map.entry("lair_statue", StructureMarkers::lairStatue),
        Map.entry("remnant", StructureMarkers::remnant),
        Map.entry("pedestal", (spot, value) -> spot.set(spot.pick(EnergyBlocks.ENERGY_PEDESTALS.subList(0, 4)))),
        Map.entry("crystal", StructureMarkers::crystal),
        Map.entry("crate", StructureMarkers::crate));

    @FunctionalInterface
    private interface Marker {
        void place(Spot spot, String value);
    }

    private StructureMarkers() {}

    public static boolean isKnown(String marker) {
        return MARKERS.containsKey(name(marker));
    }

    static void place(String marker, Spot spot) {
        spot.set(Blocks.AIR);
        Marker known = MARKERS.get(name(marker));
        if (known == null) {
            ModInfo.LOGGER.error("Unknown marker {} in the template {}", marker, spot.piece.path());
            return;
        }
        known.place(spot, marker.substring(marker.indexOf(':') + 1));
    }

    private static String name(String marker) {
        int colon = marker.indexOf(':');
        return colon < 0 ? marker : marker.substring(0, colon);
    }

    private static void tombstone(Spot spot, String value) {
        Block tombstone = GraveyardTheme.of(spot.level).tombstone(spot.level, spot.pos, spot.random);
        spot.below().facing(tombstone, "north");
    }

    private static void tree(Spot spot, String value) {
        GraveyardTheme theme = GraveyardTheme.of(spot.level);
        if (spot.random.nextInt(3) == 0) theme.tree().placeUniform(spot.level, spot.pos, spot.random);
        else spot.below().set(theme.top());
    }

    private static void treasure(Spot spot, String value) {
        GraveyardTheme theme = GraveyardTheme.of(spot.level);
        if (spot.random.nextBoolean()) spot.container(Blocks.CHEST, theme.treasure());
        else spot.set(theme.filler());
    }

    /** A statue on a pillar, an idol on a pillar, or nothing. */
    private static void shrineStatue(Spot spot, String value) {
        boolean statue = spot.random.nextFloat() < 0.3F;
        if (!statue && spot.random.nextBoolean()) return;
        spot.set(EnergyBlocks.MONOLITH_PILLAR.get());
        Spot above = spot.above();
        if (statue) {
            above.facing(above.pick(DECORATIVE_STATUES), Direction.Plane.HORIZONTAL.getRandomDirection(spot.random).getName());
            return;
        }
        above.set(EnergyBlocks.IDOL_OF_FADING.get());
        if (spot.level.getBlockEntity(above.pos) instanceof IdolOfFadingBlockEntity idol) idol.setEnergy(idol.getMaxEnergy());
    }

    /** The ground around the scion rises by one block where it is covered with grass. */
    private static void scionGrass(Spot spot, String value) {
        BlockState ground = spot.level.getBlockState(spot.pos.below());
        if (ground.getBlock() instanceof SnowyDirtBlock) spot.set(ground.getBlock());
    }

    private static void scionTree(Spot spot, String value) {
        if (spot.random.nextInt(10) != 0) return;
        spot.set(Blocks.DIRT);
        BranchedTree.darklandsOak().place(spot.level, spot.pos.above(), spot.random);
    }

    private static void lairStatue(Spot spot, String facing) {
        if (spot.random.nextInt(10) < 6) {
            spot.set(BaseBlocks.MONOLITH_STONE.get());
            return;
        }
        boolean works = ACConfig.generateStatuesInLairs.get() && spot.random.nextInt(5) == 0;
        spot.facing(spot.pick(works ? EnergyBlocks.DEITY_STATUES : DECORATIVE_STATUES), facing);
    }

    private static void remnant(Spot spot, String value) {
        if (!(MobSpawnCompat.create(BossEntities.REMNANT.get(), spot.level.getLevel()) instanceof RemnantMob remnant)) return;
        remnant.absMoveTo(spot.pos.getX() + 0.5D, spot.pos.getY(), spot.pos.getZ() + 0.5D, spot.random.nextFloat() * 360.0F, 0.0F);
        MobSpawnCompat.finalizeSpawn(spot.level, remnant, MobSpawnType.STRUCTURE);
        remnant.setProfession(profession(spot.piece.path(), spot.random));
        remnant.setPersistenceRequired();
        spot.level.addFreshEntity(remnant);
    }

    private static Profession profession(String building, RandomSource random) {
        return switch (building) {
            case "omothol/bar" -> random.nextBoolean() ? Profession.BUTCHER : Profession.FARMER;
            case "omothol/blacksmith" -> random.nextInt(3) == 0 ? Profession.MASTER_BLACKSMITH : Profession.BLACKSMITH;
            case "omothol/church" -> Profession.PRIEST;
            case "omothol/farmhouse" -> Profession.BUTCHER;
            case "omothol/house" -> random.nextBoolean() ? Profession.BANKER : Profession.FARMER;
            case "omothol/library" -> Profession.LIBRARIAN;
            default -> Profession.FARMER;
        };
    }

    private static void crystal(Spot spot, String value) {
        if (spot.random.nextBoolean()) return;
        if (spot.random.nextInt(100) == 0) spot.set(RitualBlocks.DREADLANDS_INFUSED_POWERSTONE.get());
        else spot.set(Crystals.ELEMENTS.get(spot.random.nextInt(Crystals.ELEMENTS.size())).cluster().get());
    }

    private static void crate(Spot spot, String value) {
        String content = spot.piece.claimTreasure(spot.random) ? "treasure" : "junk";
        spot.container(StructureContent.CRATE.get(), ACRef.id("chests/omothol/storage_" + content));
    }

    /** One place in a structure that is being built. */
    record Spot(TemplatePiece piece, ServerLevelAccessor level, BlockPos pos, RandomSource random) {

        Spot above() {
            return new Spot(piece, level, pos.above(), random);
        }

        Spot below() {
            return new Spot(piece, level, pos.below(), random);
        }

        <T> T pick(List<Supplier<T>> choices) {
            return choices.get(random.nextInt(choices.size())).get();
        }

        void either(Block one, Block other) {
            set(random.nextBoolean() ? one : other);
        }

        void set(Block block) {
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }

        /** Places a block that looks in this direction of the template. */
        void facing(Block block, String direction) {
            Direction facing = piece.rotation().rotate(Direction.byName(direction));
            level.setBlock(pos, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing), Block.UPDATE_CLIENTS);
        }

        void container(Block block, ResourceLocation loot) {
            set(block);
            StructureCompat.setLoot(level, pos, loot, random.nextLong());
        }
    }
}
