package com.shinoow.abyssalcraft.compat.jei;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.knowledge.client.HiddenNames;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualManifestCatalog;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest.Kind;
import com.shinoow.abyssalcraft.platform.ACRef;

/** The rituals that make an item, those that turn the offerings into something else, or those that do neither. */
final class RitualPage extends Page<RitualManifest> {

    private static final int WIDTH = 166;
    private static final int PICTURE_HEIGHT = 140;
    private static final int LINES = 5;
    private static final int CENTER_X = 72;
    private static final int CENTER_Y = 41;
    private static final int RESULT_Y = 114;
    private static final int[][] PEDESTALS = {
        {72, 5}, {98, 15}, {108, 41}, {98, 67}, {72, 78}, {46, 67}, {36, 41}, {46, 15}
    };

    /** The kind of the rituals on the page, or null for all that have no page of their own. */
    private final Kind kind;

    RitualPage(IGuiHelper gui, Kind kind) {
        super(type(id(kind), RitualManifest.class), Component.translatable("jei.abyssalcraft." + id(kind)),
            gui.createDrawableItemLike(RitualBlocks.RITUAL_ALTAR_ITEM.get()), WIDTH, PICTURE_HEIGHT + LINES * LINE_HEIGHT,
            gui.createDrawable(ACRef.id("textures/gui/container/"
                + (kind == Kind.TRANSFORMATION ? "transformation_ritual_jei.png" : "ritual_nei.png")), 5, 11, WIDTH, PICTURE_HEIGHT));
        this.kind = kind;
    }

    private static String id(Kind kind) {
        return kind == null ? "ritual" : kind.id() + "_ritual";
    }

    private static boolean hasOwnPage(Kind kind) {
        return kind == Kind.INFUSION || kind == Kind.CREATION || kind == Kind.TRANSFORMATION;
    }

    @Override
    List<RitualManifest> recipes(Level level) {
        return RitualManifestCatalog.entries().stream().filter(ritual -> !ritual.hidden())
            .filter(ritual -> kind == null ? !hasOwnPage(ritual.kind()) : ritual.kind() == kind).toList();
    }

    @Override
    List<ItemStack> makers() {
        return List.of(new ItemStack(RitualBlocks.RITUAL_ALTAR_ITEM.get()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RitualManifest ritual, IFocusGroup focuses) {
        boolean transforms = kind == Kind.TRANSFORMATION;
        if (!ritual.center().isEmpty()) {
            builder.addInputSlot(CENTER_X, CENTER_Y).addItemStacks(ritual.center().examples());
        }
        List<Requirement> offerings = ritual.offeringLayout();
        for (int index = 0; index < offerings.size(); index++) {
            if (offerings.get(index).isEmpty()) continue;
            builder.addInputSlot(PEDESTALS[index][0], PEDESTALS[index][1]).addItemStacks(offerings.get(index).examples());
        }
        if (transforms) {
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 20, RESULT_Y).addItemStacks(ritual.offerings().get(0).examples());
        }
        if (ritual.result() != null) {
            builder.addOutputSlot(CENTER_X, RESULT_Y).addItemStack(new ItemStack(BuiltInRegistries.ITEM.get(ritual.result())));
        }
        builder.addSlot(RecipeIngredientRole.CATALYST, 14, transforms ? 87 : 108)
            .addItemStack(new ItemStack(BookItems.ALL.get(ritual.bookType()).get()));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RitualManifest ritual, IFocusGroup focuses) {
        List<Component> lines = new ArrayList<>();
        lines.add(HiddenNames.of(Component.translatable(NecronomiconPages.title(ritual)), ACRef.id(ritual.id()), ritual.research()));
        lines.add(Component.translatable("jei.abyssalcraft.ritual_book_type", ritual.bookType()));
        lines.add(Component.translatable("jei.abyssalcraft.ritual_energy", (int) ritual.requiredEnergy()));
        if (ritual.dimension() != null) {
            ResourceLocation dimension = ritual.dimension().location();
            lines.add(Component.translatable("jei.abyssalcraft.ritual_dimension",
                Component.translatable(dimension.toLanguageKey("dimension"))));
        }
        if (ritual.requiresSacrifice()) lines.add(Component.translatable("jei.abyssalcraft.ritual_sacrifice"));
        addLines(builder, 2, PICTURE_HEIGHT, lines);
    }
}
