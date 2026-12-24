package com.shinoow.abyssalcraft.content;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.block.GhoulHeadBlocks;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.creature.block.TombstoneBlocks;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.EnergyItems;
import com.shinoow.abyssalcraft.content.equipment.ArmorItems;
import com.shinoow.abyssalcraft.content.equipment.SoulReaperItems;
import com.shinoow.abyssalcraft.content.equipment.ToolItems;
import com.shinoow.abyssalcraft.content.food.FoodItems;
import com.shinoow.abyssalcraft.content.food.MiscItems;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.knowledge.LostPageItem;
import com.shinoow.abyssalcraft.content.machine.Engravings;
import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagItems;
import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStands;
import com.shinoow.abyssalcraft.content.machine.materializer.Materializers;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTables;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformers;
import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.content.material.MachineContentItems;
import com.shinoow.abyssalcraft.content.material.MaterialItems;
import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.tablet.TabletItems;
import com.shinoow.abyssalcraft.content.transfer.TransferContent;
import com.shinoow.abyssalcraft.content.world.portal.PortalBlocks;
import com.shinoow.abyssalcraft.content.world.portal.PortalItems;
import com.shinoow.abyssalcraft.content.world.structure.StructureContent;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeGate;
import com.shinoow.abyssalcraft.core.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.core.spell.Spell;
import com.shinoow.abyssalcraft.core.spell.SpellRegistry;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.fluid.ModFluid;

/** The creative tabs. Together they show every item of the mod, module by module. */
public final class ModCreativeTabs {

    public static final ModRegistrar<CreativeModeTab> TABS =
        ModRegistrar.of(Registries.CREATIVE_MODE_TAB, ModInfo.MOD_ID);

    private static final Predicate<Item> ANY = item -> true;
    private static final Predicate<Item> BLOCK = BlockItem.class::isInstance;
    private static final Predicate<Item> SWORD = SwordItem.class::isInstance;

    static {
        tab("blocks", "darkstone", shelf -> {
            for (ModRegistrar<Item> items : List.of(BaseBlocks.ITEMS, OreBlocks.ITEMS, Materializers.ITEMS,
                    Machines.ITEMS, StateTransformers.ITEMS, RendingPedestals.ITEMS, ResearchTables.ITEMS,
                    BrewingStands.ITEMS, EnergyBlocks.ITEMS, RitualBlocks.ITEMS, PortalBlocks.ITEMS,
                    TransferContent.ITEMS, GhoulHeadBlocks.ITEMS, ShoggothBlocks.ITEMS, StructureContent.ITEMS)) {
                shelf.add(items, BLOCK);
            }
        });
        tab("items", "abyssalnite_ingot", shelf -> {
            for (ModRegistrar<Item> items : List.of(MaterialItems.ITEMS, Engravings.ITEMS, CrystalBagItems.ITEMS,
                    ModFluid.ITEMS, MiscItems.ITEMS, PortalItems.ITEMS, RitualItems.ITEMS, TabletItems.ITEMS,
                    EnergyItems.ITEMS, TransferContent.ITEMS)) {
                shelf.add(items, BLOCK.negate());
            }
            shelf.add(BookItems.ITEMS, item -> item != BookItems.LOST_PAGE.get());
            ResearchRegistry.instance().getResearchItems().stream()
                .filter(research -> !KnowledgeGate.mustBeEarned(research)).map(LostPageItem::of).forEach(shelf::add);
            for (ModRegistrar<Item> eggs : List.of(CommonEntities.ITEMS, DemonEntities.ITEMS, AntiEntities.ITEMS,
                    GhoulEntities.ITEMS, ShoggothEntities.ITEMS, BossEntities.ITEMS)) {
                shelf.add(eggs, ANY);
            }
        });
        tab("tools", "abyssalnite_axe", shelf -> {
            shelf.add(ToolItems.ITEMS, SWORD.negate());
            shelf.add(MachineContentItems.ITEMS, ANY);
        });
        tab("combat", "abyssalnite_sword", shelf -> {
            shelf.add(ToolItems.ITEMS, SWORD);
            shelf.add(SoulReaperItems.ITEMS, ANY);
            shelf.add(ArmorItems.ITEMS, ANY);
        });
        tab("food", "abyssal_ghoul_flesh", shelf -> shelf.add(FoodItems.ITEMS, ANY));
        tab("decorations", "mural", shelf -> {
            shelf.add(DecoBlocks.ITEMS, ANY);
            shelf.add(TombstoneBlocks.ITEMS, ANY);
        });
        tab("spells", "greater_scroll", shelf -> {
            shelf.add(ScrollItems.ITEMS, ANY);
            ItemStack scroll = new ItemStack(ScrollItems.GREATER.get());
            for (Spell spell : SpellRegistry.instance().getSpells()) shelf.add(ScrollItem.inscribe(scroll, spell));
        });
        tab("crystals", "crystal_coralium", shelf -> {
            for (Crystals.Element element : Crystals.ELEMENTS) shelf.add(new ItemStack(element.crystal().get()));
            for (Crystals.Element element : Crystals.ELEMENTS) shelf.add(new ItemStack(element.shard().get()));
            for (Crystals.Element element : Crystals.ELEMENTS) shelf.add(new ItemStack(element.fragment().get()));
            for (Crystals.Element element : Crystals.ELEMENTS) shelf.add(new ItemStack(element.cluster().get()));
        });
    }

    private ModCreativeTabs() {}

    private static void tab(String id, String icon, Consumer<Shelf> contents) {
        TABS.register(id, () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.abyssalcraft." + id))
            .icon(() -> new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id(icon))))
            .displayItems((parameters, output) -> contents.accept(output::accept))
            .build());
    }

    /** Takes the items of a tab in the order in which they are shown. */
    private interface Shelf {

        void add(ItemStack stack);

        /** The items of a module. Those that hold energy are also shown full. */
        default void add(ModRegistrar<Item> items, Predicate<Item> filter) {
            for (Supplier<? extends Item> entry : items.entries()) {
                Item item = entry.get();
                if (!filter.test(item)) continue;
                ItemStack stack = new ItemStack(item);
                add(stack);
                if (item instanceof IEnergyContainerItem holder) {
                    ItemStack full = stack.copy();
                    holder.setEnergy(full, holder.getMaxEnergy(full));
                    add(full);
                }
            }
        }
    }
}
