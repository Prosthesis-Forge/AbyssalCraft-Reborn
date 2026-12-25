package com.shinoow.abyssalcraft.compat.jei;

import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.item.SpawnEggCompat;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** The essences that staffs of rending draw out of creatures, which stand here as their spawn eggs. */
final class RendingPage extends Page<RendingRecipe> {

    RendingPage(IGuiHelper gui) {
        super(type("rending", RendingRecipe.class), Component.translatable("jei.abyssalcraft.rending"),
            gui.createDrawableItemLike(RitualItems.STAFF_OF_RENDING.get()), 125, 54, null);
    }

    @Override
    List<RendingRecipe> recipes(Level level) {
        return RendingRecipe.all(level);
    }

    @Override
    List<ItemStack> makers() {
        return Stream.of(RitualItems.STAFF_OF_RENDING.get(), RendingPedestals.RENDING_PEDESTAL_ITEM.get())
            .map(ItemStack::new).toList();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RendingRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(1, 1).setStandardSlotBackground().addItemStacks(eggs(recipe.creatures()));
        builder.addOutputSlot(108, 1).setStandardSlotBackground().addItemStack(recipe.result());
    }

    private static List<ItemStack> eggs(TagKey<EntityType<?>> creatures) {
        return RegistryCompat.members(BuiltInRegistries.ENTITY_TYPE, creatures).stream()
            .map(SpawnEggCompat::of).filter(egg -> !egg.isEmpty()).toList();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RendingRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(51, 1);
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("jei.abyssalcraft.essence_type", recipe.energyName()));
        lines.add(Component.translatable("jei.abyssalcraft.rending_energy", recipe.amount()));
        recipe.dimension().ifPresent(dimension -> lines.add(Component.translatable("jei.abyssalcraft.ritual_dimension",
            Component.translatable(ACRef.of(dimension).toLanguageKey("dimension")))));
        addLines(builder, 1, 24, lines);
    }
}
