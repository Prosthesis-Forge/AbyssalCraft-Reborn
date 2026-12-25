package com.shinoow.abyssalcraft.content.world.portal;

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
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** Normal and unchained Portal Anchor content. */
public final class PortalBlocks {

    private PortalBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);

    public static final Supplier<PortalAnchorBlock> PORTAL_ANCHOR = anchor("portal_anchor", false);
    public static final Supplier<PortalAnchorBlock> UNCHAINED_PORTAL_ANCHOR =
        anchor("unchained_portal_anchor", true);

    public static final Supplier<BlockItem> PORTAL_ANCHOR_ITEM = item("portal_anchor", PORTAL_ANCHOR);
    public static final Supplier<BlockItem> UNCHAINED_PORTAL_ANCHOR_ITEM =
        item("unchained_portal_anchor", UNCHAINED_PORTAL_ANCHOR);

    public static final Supplier<BlockEntityType<PortalAnchorBlockEntity>> PORTAL_ANCHOR_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "portal_anchor",
            PortalAnchorBlockEntity::new, PORTAL_ANCHOR, UNCHAINED_PORTAL_ANCHOR);

    private static Supplier<PortalAnchorBlock> anchor(String id, boolean unchained) {
        return BLOCKS.register(id, () -> new PortalAnchorBlock(BlockFactory.properties().mapColor(MapColor.STONE)
            .strength(10.0F, 24.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion(), unchained));
    }

    private static Supplier<BlockItem> item(String id, Supplier<? extends Block> block) {
        return ITEMS.register(id, () -> new BlockItem(block.get(), ItemCompat.properties()));
    }
}
