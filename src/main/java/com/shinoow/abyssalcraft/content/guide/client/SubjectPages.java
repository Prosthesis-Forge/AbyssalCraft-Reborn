package com.shinoow.abyssalcraft.content.guide.client;

import com.shinoow.abyssalcraft.content.energy.place.PlaceOfPower;
import com.shinoow.abyssalcraft.content.energy.place.PlacesOfPower;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.content.ritual.Ritual;
import com.shinoow.abyssalcraft.content.ritual.Rituals;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.spell.Spell;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.core.knowledge.Research;
import com.shinoow.abyssalcraft.core.knowledge.Researches;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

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
            case "ritual" -> ritual(Rituals.get(id), pen);
            case "spell" -> spell(Spells.get(id), pen);
            case "place_of_power" -> place(PlacesOfPower.get(id), pen);
            case "research" -> research(id, pen);
            default -> throw new IllegalArgumentException("Nothing is known about " + kind + " " + id);
        }
    }

    public static void layout(String kind, String id, PagePen pen) {
        switch (kind) {
            case "ritual" -> {
                Ritual ritual = Rituals.get(id);
                pen.title(text("ritual.layout"), 0);
                ring(pen, shown(ritual.middle()), ritual.layout());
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
            case "place_of_power" -> layers(PlacesOfPower.get(id), pen);
            default -> throw new IllegalArgumentException("There is no picture of " + kind + " " + id);
        }
    }

    private static void ritual(Ritual ritual, PagePen pen) {
        List<Component> facts = new ArrayList<>();
        facts.add(text("ritual.kind", Component.translatable("jei.abyssalcraft.ritual_kind." + ritual.kind().id())));
        facts.add(text("energy", ritual.energy()));
        facts.add(text("book_tier", ritual.book()));
        facts.add(text("dimension", ritual.dimension() == null ? text("any")
            : Component.translatable(Util.makeDescriptionId("dimension", ACRef.of(ritual.dimension())))));
        facts.add(text("sacrifice", onOff(ritual.sacrifice())));
        if (ritual.result() != null) facts.add(text("ritual.result", name(ritual.result())));
        if (!ritual.targets().isEmpty()) {
            facts.add(text("ritual.targets", ComponentUtils.formatList(ritual.targets(), SubjectPages::name)));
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

    private static void place(PlaceOfPower place, PagePen pen) {
        write(pen, Component.translatable(NecronomiconPages.title(place)), List.of(
            text("book_tier", 0),
            text("structure.blocks", Component.translatable("ac.structure." + place.id() + ".blocks")),
            text("structure.amplifier", text("amplifier.range"), place.range()),
            text("structure.activation")));
    }

    private static void research(String id, PagePen pen) {
        Research research = Researches.get(ACRef.id(id));
        pen.text(List.of(Component.translatable(research.deedKey(),
            ComponentUtils.formatList(research.targetNames(), Component::translatable))), 16);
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
    private static void layers(PlaceOfPower place, PagePen pen) {
        int layer = turn(place.layers().size());
        pen.title(text("structure.layer", layer + 1, place.layers().size()), 0);
        List<String> rows = place.layers().get(layer);
        int columns = rows.get(0).length();
        int cell = Math.min(LARGEST_CELL, PagePen.WIDTH / Math.max(rows.size(), columns));
        int left = CENTER - columns * cell / 2;
        int top = RING_Y - rows.size() * cell / 2;
        for (int z = 0; z < rows.size(); z++) {
            for (int x = 0; x < columns; x++) {
                char sign = rows.get(z).charAt(x);
                List<? extends Supplier<? extends Block>> blocks = PlaceOfPower.examples(sign);
                if (!blocks.isEmpty()) {
                    pen.item(new ItemStack(blocks.get(turn(blocks.size())).get()), left + x * cell + 2, top + z * cell + 2, cell - 4);
                }
                if (sign == PlaceOfPower.CORE) pen.frame(left + x * cell + 1, top + z * cell + 1, cell - 2, FRAME);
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
        return BuiltInRegistries.ITEM.containsKey(id) ? new ItemStack(BuiltInRegistries.ITEM.get(id)).getHoverName()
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
