package com.shinoow.abyssalcraft.content.world.structure;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.block.TombstoneBlocks;
import com.shinoow.abyssalcraft.content.world.feature.BranchedTree;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.ACRef;

/** What a graveyard is made of in each dimension. */
enum GraveyardTheme {
    OVERWORLD(() -> Blocks.GRASS_BLOCK, () -> Blocks.DIRT, () -> Blocks.COBBLESTONE_SLAB,
        TombstoneBlocks.STONE),
    ABYSSAL_WASTELAND(DecoBlocks.FUSED_ABYSSAL_SAND, DecoBlocks.ABYSSAL_SAND, BaseBlocks.ABYSSAL_COBBLESTONE_SLAB,
        TombstoneBlocks.ABYSSAL_STONE, TombstoneBlocks.CORALIUM_STONE),
    DREADLANDS(DecoBlocks.DREADLANDS_GRASS, DecoBlocks.DREADLANDS_DIRT, BaseBlocks.DREADSTONE_COBBLESTONE_SLAB,
        TombstoneBlocks.DREADSTONE, TombstoneBlocks.ELYSIAN_STONE),
    OMOTHOL(BaseBlocks.OMOTHOL_STONE, BaseBlocks.OMOTHOL_STONE, BaseBlocks.DARKSTONE_COBBLESTONE_SLAB,
        TombstoneBlocks.OMOTHOL_STONE, TombstoneBlocks.ETHAXIUM),
    DARK_REALM(BaseBlocks.DARKSTONE, BaseBlocks.DARKSTONE, BaseBlocks.DARKSTONE_COBBLESTONE_SLAB,
        TombstoneBlocks.DARKSTONE);

    private final Supplier<? extends Block> top;
    private final Supplier<? extends Block> filler;
    private final Supplier<? extends Block> slab;
    private final List<Supplier<Block>> tombstones;

    @SafeVarargs
    GraveyardTheme(Supplier<? extends Block> top, Supplier<? extends Block> filler, Supplier<? extends Block> slab,
                   Supplier<Block>... tombstones) {
        this.top = top;
        this.filler = filler;
        this.slab = slab;
        this.tombstones = List.of(tombstones);
    }

    static GraveyardTheme of(ServerLevelAccessor level) {
        ResourceKey<Level> dimension = level.getLevel().dimension();
        if (dimension == ACDimensions.ABYSSAL_WASTELAND) return ABYSSAL_WASTELAND;
        if (dimension == ACDimensions.DREADLANDS) return DREADLANDS;
        if (dimension == ACDimensions.OMOTHOL) return OMOTHOL;
        if (dimension == ACDimensions.DARK_REALM) return DARK_REALM;
        return OVERWORLD;
    }

    /** The templates are built of grass, dirt, and sand where the slabs go. */
    StructureProcessor materials() {
        return StructureStyles.replacing(StructureStyles.rule(Blocks.GRASS_BLOCK, top.get()),
            StructureStyles.rule(Blocks.DIRT, filler.get()), StructureStyles.rule(Blocks.SAND, slab.get()));
    }

    Block top() {
        return top.get();
    }

    Block filler() {
        return filler.get();
    }

    /** One grave in ten is a dark one, and so is every grave in the Darklands. */
    Block tombstone(ServerLevelAccessor level, BlockPos pos, RandomSource random) {
        if (random.nextInt(10) == 0 || level.getBiome(pos).is(ACBiomes.IS_DARKLANDS)) return TombstoneBlocks.DARKSTONE.get();
        return tombstones.get(random.nextInt(tombstones.size())).get();
    }

    BranchedTree tree() {
        return switch (this) {
            case ABYSSAL_WASTELAND -> BranchedTree.dead();
            case DREADLANDS -> BranchedTree.dreadwood();
            default -> BranchedTree.darklandsOak();
        };
    }

    ResourceLocation treasure() {
        return ACRef.id("chests/graveyard/" + name().toLowerCase(Locale.ROOT));
    }
}
