package com.shinoow.abyssalcraft.content.guide.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.shinoow.abyssalcraft.content.energy.place.EnergyStructures;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeContent;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualManifestCatalog;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.spell.Spell;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.energy.place.IPlaceOfPower;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The pages about rituals, spells, Places of Power and researches, which the mod writes itself. A subject has a page with
 * the facts and, except for a research, one that shows what it is made of.
 */
public final class SubjectPages {

    private static final String KEYS = "gui.abyssalcraft.necronomicon.patchouli.";
    private static final int CENTER = PagePen.WIDTH / 2;
    private static final int RING_Y = 66;
    private static final int RING = 40;
    private static final int ITEM = 16;
    private static final int LARGEST_CELL = 20;
    private static final int FRAME = 0xFF8A2BE2;
    private static final long TURN_MILLIS = 1500L;

    private SubjectPages() {}

    public static void facts(String kind, String id, PagePen pen) {
        switch (kind) {
            case "ritual" -> ritual(RitualManifestCatalog.get(id), pen);
            case "spell" -> spell(Spells.get(id), pen);
            case "place_of_power" -> place(place(id), pen);
            case "research" -> research(id, pen);
            default -> throw new IllegalArgumentException("Nothing is known about " + kind + " " + id);
        }
    }

    public static void layout(String kind, String id, PagePen pen) {
        switch (kind) {
            case "ritual" -> {
                RitualManifest ritual = RitualManifestCatalog.get(id);
                pen.title(text("ritual.layout"), 0);
                ring(pen, shown(ritual.center()), ritual.offeringLayout());
                if (ritual.result() != null) pen.item(new ItemStack(BuiltInRegistries.ITEM.get(ritual.result())), CENTER - ITEM / 2, 126, ITEM);
            }
            case "spell" -> {
                Spell spell = Spells.get(id);
                pen.title(text("spell.reagents"), 0);
                ItemStack scroll = ScrollItems.ALL.stream().map(item -> item.get()).filter(item -> item.type() == spell.scroll())
                    .findFirst().map(ItemStack::new).orElseThrow();
                List<Requirement> reagents = new ArrayList<>(spell.reagents());
                while (reagents.size() < Spell.REAGENTS) reagents.add(Requirement.NOTHING);
                ring(pen, ScrollItem.inscribe(scroll, spell), reagents);
            }
            case "place_of_power" -> layers(place(id), pen);
            default -> throw new IllegalArgumentException("There is no picture of " + kind + " " + id);
        }
    }

    private static void ritual(RitualManifest ritual, PagePen pen) {
        List<Component> facts = new ArrayList<>();
        facts.add(text("ritual.kind", Component.translatable("jei.abyssalcraft.ritual_kind." + ritual.kind().id())));
        facts.add(text("energy", number(ritual.requiredEnergy())));
        facts.add(text("book_tier", ritual.bookType()));
        facts.add(text("dimension", ritual.dimension() == null ? text("any")
            : Component.translatable(Util.makeDescriptionId("dimension", ritual.dimension().location()))));
        facts.add(text("sacrifice", onOff(ritual.requiresSacrifice())));
        if (ritual.result() != null) facts.add(text("ritual.result", name(ritual.result())));
        if (!ritual.actionTargets().isEmpty()) {
            facts.add(text("ritual.targets", ComponentUtils.formatList(ritual.actionTargets(), SubjectPages::name)));
        }
        write(pen, Component.translatable(NecronomiconPages.title(ritual)), facts);
    }

    private static void spell(Spell spell, PagePen pen) {
        write(pen, Component.translatable(spell.translationKey()), List.of(
            text("energy", spell.energy()),
            text("book_tier", spell.book()),
            text("spell.scroll", Component.translatable("jei.abyssalcraft.scroll_type." + spell.scroll().name().toLowerCase(Locale.ROOT))),
            text("spell.target", Component.translatable("jei.abyssalcraft.spell_target." + spell.target().name().toLowerCase(Locale.ROOT))),
            text("spell.charging", onOff(spell.charged()))));
    }

    private static IPlaceOfPower place(String id) {
        return EnergyStructures.ALL.stream().filter(place -> place.getIdentifier().equals(id)).findFirst().orElseThrow();
    }

    private static void place(IPlaceOfPower place, PagePen pen) {
        List<Component> facts = new ArrayList<>();
        facts.add(text("book_tier", place.getBookType()));
        facts.add(text("structure.blocks", Component.translatable(place.getRequiredBlockNamesKey())));
        for (AmplifierType type : AmplifierType.values()) {
            float amplifier = place.getAmplifier(type);
            if (amplifier != 0.0F) facts.add(text("structure.amplifier",
                text("amplifier." + type.name().toLowerCase(Locale.ROOT)), number(amplifier)));
        }
        facts.add(text("structure.activation"));
        write(pen, Component.translatable(NecronomiconPages.title(place)), facts);
    }

    private static void research(String id, PagePen pen) {
        IResearchItem research = KnowledgeContent.researches().stream()
            .filter(candidate -> candidate.getID().getPath().equals(id)).findFirst().orElseThrow();
        pen.text(List.of(Component.translatable(ResearchAdvancements.conditionKey(research),
            ComponentUtils.formatList(ResearchAdvancements.conditionTargets(research), Component::translatable))), 16);
    }

    private static void write(PagePen pen, Component title, List<Component> facts) {
        pen.title(title, 0);
        pen.text(facts, 16);
    }

    /** Shows one item in the middle and the others around it, beginning at the top. */
    private static void ring(PagePen pen, ItemStack middle, List<Requirement> around) {
        pen.item(middle, CENTER - ITEM / 2, RING_Y - ITEM / 2, ITEM);
        for (int place = 0; place < around.size(); place++) {
            double angle = Math.PI * 2.0D * place / around.size();
            pen.item(shown(around.get(place)), CENTER - ITEM / 2 + (int) Math.round(Math.sin(angle) * RING),
                RING_Y - ITEM / 2 - (int) Math.round(Math.cos(angle) * RING), ITEM);
        }
    }

    /** Shows the layers of a place one after the other from above and marks the block that forms it. */
    private static void layers(IPlaceOfPower place, PagePen pen) {
        BlockState[][][] layers = place.getRenderData();
        int layer = turn(layers.length);
        pen.title(text("structure.layer", layer + 1, layers.length), 0);
        BlockState[][] rows = layers[layer];
        int columns = rows[0].length;
        int cell = Math.min(LARGEST_CELL, PagePen.WIDTH / Math.max(rows.length, columns));
        int left = CENTER - rows.length * cell / 2;
        int top = RING_Y - columns * cell / 2;
        BlockPos activation = place.getActivationPointForRender();
        for (int x = 0; x < rows.length; x++) {
            for (int z = 0; z < columns; z++) {
                if (rows[x][z] != null) pen.item(new ItemStack(rows[x][z].getBlock()), left + x * cell + 2, top + z * cell + 2, cell - 4);
                if (activation.equals(new BlockPos(x, layer, z))) pen.frame(left + x * cell + 1, top + z * cell + 1, cell - 2, FRAME);
            }
        }
    }

    private static ItemStack shown(Requirement requirement) {
        List<ItemStack> examples = requirement.examples();
        return examples.isEmpty() ? ItemStack.EMPTY : examples.get(turn(examples.size()));
    }

    /** Counts from zero to below {@code count} over time. */
    private static int turn(int count) {
        return (int) (Util.getMillis() / TURN_MILLIS % count);
    }

    private static Component name(ResourceLocation id) {
        return BuiltInRegistries.ITEM.containsKey(id) ? BuiltInRegistries.ITEM.get(id).getDescription()
            : BuiltInRegistries.ENTITY_TYPE.get(id).getDescription();
    }

    private static Component text(String key, Object... values) {
        return Component.translatable(KEYS + key, values);
    }

    private static Component onOff(boolean on) {
        return Component.translatable(on ? "options.on" : "options.off");
    }

    private static String number(float value) {
        return value == (int) value ? Integer.toString((int) value) : Float.toString(value);
    }
}
