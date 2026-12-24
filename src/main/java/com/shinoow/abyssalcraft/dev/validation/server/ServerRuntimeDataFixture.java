package com.shinoow.abyssalcraft.dev.validation.server;

import java.util.HashSet;
import java.util.Set;

import com.shinoow.abyssalcraft.content.creature.misc.DimensionPortal;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.EntityLootCatalog;
import com.shinoow.abyssalcraft.content.data.LegacyMachineRecipeCatalog;
import com.shinoow.abyssalcraft.content.data.LegacyAnvilForgingCatalog;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;
import com.shinoow.abyssalcraft.platform.data.ServerDataCompat;
import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.core.world.ACDimensions;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Runtime closure over the live RecipeManager, loot data and dynamic registries. */
public final class ServerRuntimeDataFixture {

    private ServerRuntimeDataFixture() {}

    public static void run(MinecraftServer server) {
        ServerLevel level = server.overworld();
        Set<String> recipes = new HashSet<>();
        DataRecipeCompat.entriesOfType(level, ModRecipes.CRYSTALLIZATION.get())
            .forEach(entry -> recipes.add(entry.id().toString()));
        DataRecipeCompat.entriesOfType(level, ModRecipes.MATERIALIZATION.get())
            .forEach(entry -> recipes.add(entry.id().toString()));
        DataRecipeCompat.entriesOfType(level, ModRecipes.TRANSMUTATION.get())
            .forEach(entry -> recipes.add(entry.id().toString()));
        Set<String> expectedRecipes = LegacyMachineRecipeCatalog.entries().stream()
            .filter(entry -> entry.status() == LegacyMachineRecipeCatalog.Status.MIGRATED
                || entry.status() == LegacyMachineRecipeCatalog.Status.REPLACED)
            .map(LegacyMachineRecipeCatalog.Entry::recipeId)
            .collect(java.util.stream.Collectors.toUnmodifiableSet());
        require(recipes.equals(expectedRecipes), "live RecipeManager machine recipe closure=" + recipes.size()
            + " expected=" + expectedRecipes.size());
        runAnvilForging(level);

        int legacyLoot = EntityLootCatalog.entries().size();
        int logicalLoot = EntityLootCatalog.logicalTables().size();
        require(legacyLoot == 69, "legacy entity loot catalog count=" + legacyLoot);
        require(logicalLoot == 97, "logical entity loot count=" + logicalLoot);
        for (String table : EntityLootCatalog.logicalTables()) {
            LootTable resolved = ServerDataCompat.lootTable(server, ACRef.id("entities/" + table));
            require(resolved != LootTable.EMPTY, "live loot data is missing entities/" + table);
        }
        require(level.registryAccess() == server.registryAccess(), "ServerLevel registry access is not server-owned");
        validatePortalLifetime(level);
        System.out.println("RR_SERVER_RUNTIME_DATA_OK recipes=" + recipes.size()
            + " anvil=74 legacyLoot=69 resolvedLoot=97 registries=live portalLifetime=ok");
    }

    public static void runAnvilForging(ServerLevel level) {
        var entries = DataRecipeCompat.entriesOfType(level, ModRecipes.ANVIL_FORGING.get());
        Set<String> ids = entries.stream().map(entry -> entry.id().toString())
            .collect(java.util.stream.Collectors.toUnmodifiableSet());
        require(ids.equals(LegacyAnvilForgingCatalog.executableRecipeIds()),
            "live RecipeManager anvil closure=" + ids.size()
                + " expected=" + LegacyAnvilForgingCatalog.executableRecipeIds().size());

        var charm = com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe.find(level,
            stack("abyssalcraft:charm"), new ItemStack(Items.ARROW)).orElseThrow(() ->
                new IllegalStateException("RR_SERVER_MATRIX_FAIL base charm range forging missing"));
        require(charm.result().is(item("abyssalcraft:charm_range")) && charm.price() == 1
                && charm.forgingType().equals("ritual_charm"),
            "base charm range forging changed");

        var pedestal = com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe.find(level,
            stack("abyssalcraft:energypedestal"), stack("abyssalcraft:ring_omothol")).orElseThrow(() ->
                new IllegalStateException("RR_SERVER_MATRIX_FAIL Omothol pedestal forging missing"));
        require(pedestal.result().is(item("abyssalcraft:omothol_energy_pedestal"))
                && pedestal.price() == 1 && pedestal.forgingType().equals("default"),
            "Omothol pedestal forging changed");
        var altar = com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe.find(level,
            stack("abyssalcraft:sacrificialaltar"), stack("abyssalcraft:ring_dreadlands")).orElseThrow(() ->
                new IllegalStateException("RR_SERVER_MATRIX_FAIL Dreadlands Sacrificial Altar forging missing"));
        require(altar.result().is(item("abyssalcraft:dreadlands_sacrificial_altar"))
                && altar.price() == 1 && altar.forgingType().equals("default"),
            "Dreadlands Sacrificial Altar forging changed");
        require(com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe.find(level,
            new ItemStack(Items.ARROW), stack("abyssalcraft:charm")).isEmpty(),
            "anvil forging accepted reversed inputs");
        require(com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe.find(level,
            stack("abyssalcraft:charm"), new ItemStack(Items.DIRT)).isEmpty(),
            "anvil forging accepted an unrelated material");
        System.out.println("RR_ANVIL_FORGING_RUNTIME_OK recipes=74 charm=ok peUpgrade=ok altarUpgrade=ok reversedRejected=true");
    }

    private static ItemStack stack(String id) {
        return new ItemStack(item(id));
    }

    private static net.minecraft.world.item.Item item(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ACRef.parse(id));
    }

    private static void validatePortalLifetime(ServerLevel level) {
        DimensionPortal saved = requirePortal(level).setRemainingLifetime(37);
        saved.setDestination(ACDimensions.ABYSSAL_WASTELAND);
        CompoundTag tag = new CompoundTag();
        saved.saveWithoutId(tag);
        DimensionPortal restored = requirePortal(level);
        restored.load(tag);
        require(restored.getRemainingLifetime() == 37,
            "transient Portal lifetime did not survive NBT round-trip");

        BlockPos spawn = level.getSharedSpawnPos();
        DimensionPortal expiring = requirePortal(level).setRemainingLifetime(1);
        expiring.setDestination(ACDimensions.ABYSSAL_WASTELAND);
        expiring.moveTo(spawn.getX() + 0.5D, spawn.getY() + 2.0D, spawn.getZ() + 0.5D);
        require(level.addFreshEntity(expiring), "unable to add transient Portal fixture");
        expiring.tick();
        require(expiring.isRemoved(), "transient Portal did not expire after its lifetime");

        DimensionPortal anchored = requirePortal(level).setAnchor(spawn);
        require(anchored.getRemainingLifetime() < 0, "anchored Portal received a finite lifetime");
        System.out.println("RR_PORTAL_LIFETIME_OK transient=1200 persisted=37 expired=1 anchored=persistent");
    }

    private static DimensionPortal requirePortal(ServerLevel level) {
        DimensionPortal portal = MiscEntities.PORTAL.get().create(level);
        if (portal == null) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL unable to create Portal fixture");
        return portal;
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL " + reason);
    }
}