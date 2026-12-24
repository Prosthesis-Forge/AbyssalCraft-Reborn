package com.shinoow.abyssalcraft.dev.validation.server;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.content.ModCreativeTabs;
import com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;
import com.shinoow.abyssalcraft.platform.data.ServerDataCompat;
import com.shinoow.abyssalcraft.core.recipe.ModRecipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Checks that the running server has loaded the recipes and drops of the mod. */
public final class ServerRuntimeDataFixture {

    private ServerRuntimeDataFixture() {}

    public static void run(MinecraftServer server) {
        ServerLevel level = server.overworld();
        for (RecipeType<? extends DataRecipeCompat> type : List.of(ModRecipes.CRYSTALLIZATION.type(), ModRecipes.TRANSMUTATION.type(),
                ModRecipes.ENGRAVING.type(), ModRecipes.MATERIALIZATION.get(), ModRecipes.RENDING.get())) {
            require(!DataRecipeCompat.entriesOfType(level, type).isEmpty(), "no recipes of the type " + type);
        }
        runAnvilForging(level);
        for (String creature : new String[] {"ghoul", "chagaroth", "jzahar", "abyssalzombie"}) {
            require(ServerDataCompat.lootTable(server, ACRef.id("entities/" + creature)) != LootTable.EMPTY,
                creature + " drops nothing");
        }
        runCreativeTabs(level);
        System.out.println("RR_SERVER_RUNTIME_DATA_OK");
    }

    /** Every item of the mod is in a creative tab. */
    private static void runCreativeTabs(ServerLevel level) {
        Set<Item> shown = new HashSet<>();
        for (Supplier<? extends CreativeModeTab> tab : ModCreativeTabs.TABS.entries()) {
            tab.get().buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), true, level.registryAccess()));
            tab.get().getDisplayItems().forEach(stack -> shown.add(stack.getItem()));
        }
        List<ResourceLocation> missing = BuiltInRegistries.ITEM.entrySet().stream()
            .filter(entry -> entry.getKey().location().getNamespace().equals(ModInfo.MOD_ID) && !shown.contains(entry.getValue()))
            .map(entry -> entry.getKey().location()).sorted().toList();
        require(missing.isEmpty(), "no creative tab shows " + missing);
    }

    public static void runAnvilForging(ServerLevel level) {
        var charm = AnvilForgingRecipe.find(level,
            stack("abyssalcraft:charm"), new ItemStack(Items.ARROW)).orElseThrow(() ->
                new IllegalStateException("RR_SERVER_MATRIX_FAIL base charm range forging missing"));
        require(charm.result().is(item("abyssalcraft:charm_range")) && charm.price() == 1
                && charm.forgingType().equals("ritual_charm"),
            "base charm range forging changed");

        var pedestal = AnvilForgingRecipe.find(level,
            stack("abyssalcraft:energypedestal"), stack("abyssalcraft:ring_omothol")).orElseThrow(() ->
                new IllegalStateException("RR_SERVER_MATRIX_FAIL Omothol pedestal forging missing"));
        require(pedestal.result().is(item("abyssalcraft:omothol_energy_pedestal"))
                && pedestal.price() == 1 && pedestal.forgingType().equals("default"),
            "Omothol pedestal forging changed");
        var altar = AnvilForgingRecipe.find(level,
            stack("abyssalcraft:sacrificialaltar"), stack("abyssalcraft:ring_dreadlands")).orElseThrow(() ->
                new IllegalStateException("RR_SERVER_MATRIX_FAIL Dreadlands Sacrificial Altar forging missing"));
        require(altar.result().is(item("abyssalcraft:dreadlands_sacrificial_altar"))
                && altar.price() == 1 && altar.forgingType().equals("default"),
            "Dreadlands Sacrificial Altar forging changed");
        require(AnvilForgingRecipe.find(level,
            new ItemStack(Items.ARROW), stack("abyssalcraft:charm")).isEmpty(),
            "anvil forging accepted reversed inputs");
        require(AnvilForgingRecipe.find(level,
            stack("abyssalcraft:charm"), new ItemStack(Items.DIRT)).isEmpty(),
            "anvil forging accepted an unrelated material");
        System.out.println("RR_ANVIL_FORGING_RUNTIME_OK charm=ok peUpgrade=ok altarUpgrade=ok reversedRejected=true");
    }

    private static ItemStack stack(String id) {
        return new ItemStack(item(id));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ACRef.parse(id));
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL " + reason);
    }
}
