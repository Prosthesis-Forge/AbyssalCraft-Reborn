package com.shinoow.abyssalcraft.platform.dev;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//? if forge {
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraftforge.common.util.FakePlayerFactory;
//?} else {
/*import net.minecraft.server.level.ClientInformation;
import net.minecraft.world.item.crafting.CraftingInput;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
*///?}

/** What the checks need of a player who is not there. */
public final class PlayerDevCompat {

    private static final int GRID_WIDTH = 3;

    private PlayerDevCompat() {}

    public static ServerPlayer player(ServerLevel level) {
        return FakePlayerFactory.getMinecraft(level);
    }

    /** A player without a connection who, unlike {@link #player}, earns advancements. */
    public static ServerPlayer climber(ServerLevel level) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "Climber");
        //? if >=1.21 {
        /*return new ServerPlayer(level.getServer(), level, profile, ClientInformation.createDefault());
        *///?} else {
        return new ServerPlayer(level.getServer(), level, profile);
        //?}
    }

    /** Lets a player click a creature with what is in the main hand. */
    public static void interact(ServerPlayer player, Entity entity) {
        player.interactOn(entity, InteractionHand.MAIN_HAND/*? if >=26.1 {*//*, entity.position()*//*?}*/);
    }

    /** What the crafting table makes of the items, or nothing. They are laid out row by row. */
    public static ItemStack craft(ServerLevel level, ItemStack... items) {
        List<ItemStack> grid = new ArrayList<>(List.of(items));
        while (grid.size() < GRID_WIDTH * GRID_WIDTH) grid.add(ItemStack.EMPTY);
        //? if forge {
        TransientCraftingContainer input = new TransientCraftingContainer(new NoMenu(), GRID_WIDTH, GRID_WIDTH);
        for (int slot = 0; slot < grid.size(); slot++) input.setItem(slot, grid.get(slot));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
            .map(recipe -> recipe.assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        //?} else {
        /*CraftingInput input = CraftingInput.of(GRID_WIDTH, GRID_WIDTH, grid);
        //? if >=26.1 {
        /^return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
            .map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
        ^///?} else {
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
            .map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        //?}
        *///?}
    }

    //? if forge {
    private static final class NoMenu extends AbstractContainerMenu {

        NoMenu() {
            super(null, 0);
        }

        @Override
        public void slotsChanged(net.minecraft.world.Container changed) {}

        @Override
        public ItemStack quickMoveStack(Player player, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
    //?}
}
