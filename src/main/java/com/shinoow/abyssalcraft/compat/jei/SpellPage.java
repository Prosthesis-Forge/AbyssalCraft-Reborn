package com.shinoow.abyssalcraft.compat.jei;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.spell.Spell;
import com.shinoow.abyssalcraft.content.spell.Spells;

/** The reagents that write a spell on a scroll, and which scrolls can carry it. */
final class SpellPage extends Page<Spell> {

    private static final int WIDTH = 140;
    private static final int TEXT_Y = 44;
    private static final int LINES = 4;

    SpellPage(IGuiHelper gui) {
        super(type("spell", Spell.class), Component.translatable("jei.abyssalcraft.spell"),
            gui.createDrawableItemLike(ScrollItems.BASIC.get()), WIDTH, TEXT_Y + LINES * LINE_HEIGHT, null);
    }

    @Override
    List<Spell> recipes(Level level) {
        return Spells.ALL.stream().filter(Spell::isEnabled).toList();
    }

    @Override
    List<ItemStack> makers() {
        return BookItems.ALL.stream().map(book -> new ItemStack(book.get())).toList();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Spell spell, IFocusGroup focuses) {
        for (int index = 0; index < Spell.REAGENTS; index++) {
            builder.addInputSlot(1 + index * 18, 1).setStandardSlotBackground()
                .addItemStacks(index < spell.reagents().size() ? spell.reagents().get(index).examples() : List.of());
        }
        builder.addSlot(RecipeIngredientRole.CATALYST, WIDTH - 17, 1).setStandardSlotBackground()
            .addItemStack(new ItemStack(BookItems.ALL.get(spell.book()).get()));

        List<ItemStack> scrolls = ScrollItems.ALL.stream().map(Supplier::get)
            .filter(scroll -> scroll.type().carries(spell.scroll())).map(ItemStack::new).toList();
        builder.createFocusLink(
            builder.addInputSlot(1, 23).setStandardSlotBackground().addItemStacks(scrolls),
            builder.addOutputSlot(58, 23).setStandardSlotBackground()
                .addItemStacks(scrolls.stream().map(scroll -> ScrollItem.inscribe(scroll, spell)).toList()));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Spell spell, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(26, 23);
        addLines(builder, 1, TEXT_Y, List.of(
            Component.translatable(spell.translationKey()),
            Component.translatable("jei.abyssalcraft.ritual_book_type", spell.book()),
            Component.translatable("jei.abyssalcraft.spell_energy", spell.energy()),
            Component.translatable("jei.abyssalcraft.spell_target." + spell.target().name().toLowerCase(Locale.ROOT))));
    }
}
