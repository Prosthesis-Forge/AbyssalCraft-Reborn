package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.block.TombstoneBlocks;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** The graveyards of a dimension: a folder of templates, the stones on the graves, and what lies in the chests. */
enum GraveyardTheme {
    OVERWORLD(null, () -> Blocks.GRASS_BLOCK, () -> Blocks.STONE_BRICKS, () -> Blocks.CRACKED_STONE_BRICKS,
        TombstoneBlocks.STONE),
    ABYSSAL_WASTELAND(ACBiomes.IS_ABYSSAL_WASTELAND, DecoBlocks.FUSED_ABYSSAL_SAND, BaseBlocks.ABYSSAL_STONE_BRICK,
        BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK, TombstoneBlocks.ABYSSAL_STONE, TombstoneBlocks.CORALIUM_STONE),
    DREADLANDS(ACBiomes.IS_DREADLANDS, DecoBlocks.DREADLANDS_GRASS, BaseBlocks.DREADSTONE_BRICK,
        BaseBlocks.CRACKED_DREADSTONE_BRICK, TombstoneBlocks.DREADSTONE, TombstoneBlocks.ELYSIAN_STONE),
    OMOTHOL(ACBiomes.IS_OMOTHOL, BaseBlocks.OMOTHOL_STONE, BaseBlocks.ETHAXIUM_BRICKS,
        BaseBlocks.CRACKED_ETHAXIUM_BRICK, TombstoneBlocks.OMOTHOL_STONE, TombstoneBlocks.ETHAXIUM),
    DARK_REALM(ACBiomes.IS_DARK_REALM, BaseBlocks.DARKSTONE, BaseBlocks.DARKSTONE_BRICK,
        BaseBlocks.CRACKED_DARKSTONE_BRICK, TombstoneBlocks.DARKSTONE);

    private static final String FOLDER = "graveyard/";

    private final TagKey<Biome> biomes;
    private final Supplier<? extends Block> ground;
    private final Supplier<? extends Block> brick;
    private final Supplier<? extends Block> crackedBrick;
    private final List<Supplier<Block>> tombstones;

    @SafeVarargs
    GraveyardTheme(TagKey<Biome> biomes, Supplier<? extends Block> ground, Supplier<? extends Block> brick,
                   Supplier<? extends Block> crackedBrick, Supplier<Block>... tombstones) {
        this.biomes = biomes;
        this.ground = ground;
        this.brick = brick;
        this.crackedBrick = crackedBrick;
        this.tombstones = List.of(tombstones);
    }

    static GraveyardTheme of(Holder<Biome> biome) {
        for (GraveyardTheme theme : values()) if (theme.biomes != null && biome.is(theme.biomes)) return theme;
        return OVERWORLD;
    }

    /** @param template the path of a template of a graveyard */
    static GraveyardTheme of(String template) {
        for (GraveyardTheme theme : values()) if (template.startsWith(theme.folder() + "/")) return theme;
        return OVERWORLD;
    }

    String folder() {
        return FOLDER + name().toLowerCase(Locale.ROOT);
    }

    /** The block on which the templates stand. */
    Block ground() {
        return ground.get();
    }

    Block brick() {
        return brick.get();
    }

    Block crackedBrick() {
        return crackedBrick.get();
    }

    /** One grave in ten is a dark one, and so is every grave in the Darklands. */
    Block tombstone(Holder<Biome> biome, RandomSource random) {
        if (random.nextInt(10) == 0 || biome.is(ACBiomes.IS_DARKLANDS)) return TombstoneBlocks.DARKSTONE.get();
        return tombstones.get(random.nextInt(tombstones.size())).get();
    }

    ResourceLocation treasure() {
        return ACRef.id("chests/" + folder());
    }
}
