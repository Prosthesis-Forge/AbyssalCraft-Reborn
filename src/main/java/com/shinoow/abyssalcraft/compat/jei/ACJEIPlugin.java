package com.shinoow.abyssalcraft.compat.jei;

import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.client.MachineScreen;
import com.shinoow.abyssalcraft.content.ritual.Ritual.Kind;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.spell.Spell;
import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.core.menu.MachineMenu;
import com.shinoow.abyssalcraft.platform.ACRef;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Shows the recipes, the rituals and the spells of the mod in JEI. */
@JeiPlugin
public final class ACJEIPlugin implements IModPlugin {

    private static final int PLAYER_SLOTS = 36;

    private List<Page<?>> pages = List.of();

    @Override
    public ResourceLocation getPluginUid() {
        return ACRef.id("jei");
    }

    /** Scrolls with different spells are different things, each with a recipe of its own. */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        for (Supplier<ScrollItem> scroll : ScrollItems.ALL) {
            registration.registerSubtypeInterpreter(scroll.get(), (stack, context) -> {
                Spell spell = ScrollItem.spell(stack);
                return spell == null ? "" : spell.id();
            });
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        List<Page<?>> pages = new ArrayList<>();
        for (Machine machine : Machines.ALL) {
            pages.add(new MachinePage(gui, machine));
            if (machine.fuels() != null) pages.add(new FuelPage(gui, machine));
        }
        pages.add(new MaterializerPage(gui));
        pages.add(new AnvilPage(gui));
        pages.add(new RendingPage(gui));
        for (Kind kind : new Kind[] {Kind.CREATION, Kind.INFUSION, Kind.TRANSFORMATION, null}) {
            pages.add(new RitualPage(gui, kind));
        }
        pages.add(new SpellPage(gui));
        this.pages = pages;
        registration.addRecipeCategories(pages.toArray(Page[]::new));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        for (Page<?> page : pages) page.addRecipes(registration, level);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Page<?> page : pages) page.addMakers(registration);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        for (Machine machine : Machines.ALL) {
            int inventory = MachineBlockEntity.SLOT_RESULT + machine.results();
            int inputs = machine.fuels() == null ? 2 : 1;
            registration.addRecipeTransferHandler(MachineMenu.class, machine.menu().get(), MachinePage.type(machine),
                MachineBlockEntity.SLOT_INPUT, inputs, inventory, PLAYER_SLOTS);
            if (machine.fuels() != null) {
                registration.addRecipeTransferHandler(MachineMenu.class, machine.menu().get(), FuelPage.type(machine),
                    MachineBlockEntity.SLOT_HELPER, 1, inventory, PLAYER_SLOTS);
            }
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MachineScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<IGuiClickableArea> getGuiClickableAreas(MachineScreen screen, double mouseX, double mouseY) {
                return List.of(IGuiClickableArea.createBasic(MachineScreen.ARROW_X, MachineScreen.ARROW_Y,
                    MachineScreen.ARROW_WIDTH, MachineScreen.ARROW_HEIGHT, MachinePage.type(screen.getMenu().machine())));
            }
        });
    }
}
