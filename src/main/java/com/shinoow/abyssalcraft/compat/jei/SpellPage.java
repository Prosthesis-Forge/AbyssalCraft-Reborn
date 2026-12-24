package com.shinoow.abyssalcraft.compat.jei;

import java.util.List;
import java.util.Locale;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.knowledge.client.HiddenNames;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.spell.SpellManifestCatalog;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.core.spell.Spell;
import com.shinoow.abyssalcraft.core.spell.SpellAvailability;
import com.shinoow.abyssalcraft.core.spell.SpellManifest;
import com.shinoow.abyssalcraft.core.spell.SpellRegistry;

/** The reagents that write a spell on a scroll, and which scrolls can carry it. */
final class SpellPage extends Page<SpellManifest> {

    private static final int WIDTH = 140;
    private static final int TEXT_Y = 44;
    private static final int LINES = 4;

    SpellPage(IGuiHelper gui) {
        super(type("spell", SpellManifest.class), Component.translatable("jei.abyssalcraft.spell"),
            gui.createDrawableItemLike(ScrollItems.BASIC.get()), WIDTH, TEXT_Y + LINES * LINE_HEIGHT, null);
    }

    @Override
    List<SpellManifest> recipes(Level level) {
        return SpellManifestCatalog.entries().stream().filter(SpellAvailability::isEnabled).toList();
    }

    @Override
    List<ItemStack> makers() {
        return BookItems.ALL.stream().map(book -> new ItemStack(book.get())).toList();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SpellManifest spell, IFocusGroup focuses) {
        List<Requirement> reagents = spell.reagentLayout();
        for (int index = 0; index < reagents.size(); index++) {
            builder.addInputSlot(1 + index * 18, 1).setStandardSlotBackground().addItemStacks(reagents.get(index).examples());
        }
        builder.addSlot(RecipeIngredientRole.CATALYST, WIDTH - 17, 1).setStandardSlotBackground()
            .addItemStack(new ItemStack(BookItems.ALL.get(spell.bookType()).get()));

        Spell written = SpellRegistry.instance().getSpell(spell.id());
        List<ItemStack> scrolls = ScrollItems.ALL.stream().map(scroll -> new ItemStack(scroll.get()))
            .filter(scroll -> ((ScrollItem) scroll.getItem()).getScrollType(scroll).quality() >= spell.scrollType().quality())
            .toList();
        builder.createFocusLink(
            builder.addInputSlot(1, 23).setStandardSlotBackground().addItemStacks(scrolls),
            builder.addOutputSlot(58, 23).setStandardSlotBackground()
                .addItemStacks(scrolls.stream().map(scroll -> ScrollItem.inscribe(scroll, written)).toList()));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, SpellManifest spell, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(26, 23);
        addLines(builder, 1, TEXT_Y, List.of(
            HiddenNames.of(Component.translatable("ac.spell." + spell.id()), ACRef.id(spell.id()), spell.research()),
            Component.translatable("jei.abyssalcraft.ritual_book_type", spell.bookType()),
            Component.translatable("jei.abyssalcraft.spell_energy", (int) spell.requiredEnergy()),
            Component.translatable("jei.abyssalcraft.spell_target." + spell.targetType().name().toLowerCase(Locale.ROOT))));
    }
}
