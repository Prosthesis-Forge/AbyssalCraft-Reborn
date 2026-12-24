package com.shinoow.abyssalcraft.content.knowledge;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;

/** The five Necronomicons, and the writings that teach their reader at once. */
public final class BookItems {

    private BookItems() {}

    /** {@code minecraft:item} registrar in the AbyssalCraft namespace for the Necronomicon books. */
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    public static final Supplier<Item> NECRONOMICON = book("necronomicon", 0);
    public static final Supplier<Item> ABYSSAL_WASTELAND_NECRONOMICON = book("abyssal_wasteland_necronomicon", 1);
    public static final Supplier<Item> DREADLANDS_NECRONOMICON = book("dreadlands_necronomicon", 2);
    public static final Supplier<Item> OMOTHOL_NECRONOMICON = book("omothol_necronomicon", 3);
    public static final Supplier<Item> ABYSSALNOMICON = book("abyssalnomicon", 4);

    /** Every Necronomicon book, in tier order (for the creative tab). */
    public static final List<Supplier<Item>> ALL = List.of(
        NECRONOMICON, ABYSSAL_WASTELAND_NECRONOMICON, DREADLANDS_NECRONOMICON, OMOTHOL_NECRONOMICON, ABYSSALNOMICON);

    /** Teaches everything. */
    public static final Supplier<Item> SCRIPTURES_OF_OMNISCIENCE = ITEMS.register("scriptures_of_omniscience",
        () -> new WritingItem() {
            @Override
            protected boolean teach(ServerPlayer reader, ItemStack stack) {
                return !NecroData.of(reader).hasAllKnowledge() && ResearchAdvancements.setAllKnowledge(reader, true);
            }
        });
    public static final Supplier<Item> LOST_PAGE = ITEMS.register("lost_page", LostPageItem::new);

    private static Supplier<Item> book(String name, int bookType) {
        return ITEMS.register(name, () -> new NecronomiconItem(bookType));
    }
}
