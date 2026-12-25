package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.equipment.Rending;
import com.shinoow.abyssalcraft.content.food.FoodItems;
import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStandBlock;
import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStandBlockEntity;
import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStands;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.core.recipe.MachineRecipe;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import com.shinoow.abyssalcraft.platform.plague.PotionBrewingCompat;
import com.shinoow.abyssalcraft.platform.recipe.IngredientCompat;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Lets every machine work through every one of its recipes, the rending pedestal drain a creature, and two stands brew. */
public final class MachineFixture {

    private MachineFixture() {}

    public static void run(ServerLevel level) {
        BlockPos pos = new BlockPos(352, LevelCompat.top(level) - 8, 320);
        try {
            for (Machine machine : Machines.ALL) runMachine(level, pos, machine);
            runPedestal(level, pos);
            brew(level, pos);
            clickBlocks(level, pos);
            breakBlocks(level, pos);
        } finally {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static void runMachine(ServerLevel level, BlockPos pos, Machine machine) {
        int recipes = 0;
        for (RecipeKind.Entry<MachineRecipe> entry : machine.recipes().entries(level)) {
            MachineRecipe recipe = entry.recipe();
            level.setBlockAndUpdate(pos, machine.block().defaultBlockState());
            MachineBlockEntity block = (MachineBlockEntity) level.getBlockEntity(pos);
            List<ItemStack> inputs = IngredientCompat.examples(recipe.input());
            require(!inputs.isEmpty(), entry.id() + " has an input that does not exist");
            block.setItem(MachineBlockEntity.SLOT_INPUT, inputs.get(0).copyWithCount(1));
            block.setItem(MachineBlockEntity.SLOT_HELPER, recipe.tool().map(tool -> IngredientCompat.examples(tool).get(0).copy())
                .orElseGet(() -> machine.fuels().examples().get(0)));

            int ticks = 0;
            while (block.getItem(MachineBlockEntity.SLOT_RESULT).isEmpty() && ticks <= recipe.time()) {
                block.serverTick();
                ticks++;
            }
            require(ticks == recipe.time(), entry.id() + " takes " + ticks + " ticks instead of " + recipe.time());
            require(ItemStack.matches(block.getItem(MachineBlockEntity.SLOT_RESULT), recipe.result()), entry.id()
                + " makes " + block.getItem(MachineBlockEntity.SLOT_RESULT) + " instead of " + recipe.result());
            require(machine.results() == 1
                || ItemStack.matches(block.getItem(MachineBlockEntity.SLOT_RESULT + 1), recipe.secondaryResult()),
                entry.id() + " makes the wrong second result");
            ItemStack left = MachineItemCompat.craftingRemainder(inputs.get(0));
            require(ItemStack.matches(block.getItem(MachineBlockEntity.SLOT_INPUT), left), entry.id() + " leaves "
                + block.getItem(MachineBlockEntity.SLOT_INPUT) + " instead of " + left);
            require(recipe.tool().isEmpty() || block.getItem(MachineBlockEntity.SLOT_HELPER).getDamageValue() == 1,
                entry.id() + " does not wear its tool");
            block.clearContent();
            recipes++;
        }
        require(recipes > 0, machine.id() + " has no recipes");
        System.out.println("RR_MACHINE_OK " + machine.id() + " recipes=" + recipes);
    }

    private static void runPedestal(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, RendingPedestals.RENDING_PEDESTAL.get().defaultBlockState());
        RendingPedestalBlockEntity pedestal = (RendingPedestalBlockEntity) level.getBlockEntity(pos);
        LivingEntity shadow = creature(level, pos.east(3), CommonEntities.SHADOW_CREATURE.get());
        LivingEntity zombie = creature(level, pos.west(3), CommonEntities.ABYSSAL_ZOMBIE.get());
        try {
            for (RendingRecipe energy : RendingRecipe.all(level)) {
                require(Rending.matches(energy, shadow) == energy.energy().equals("shadow"),
                    "a shadow creature in the overworld is wrong for the energy " + energy.energy());
                require(!Rending.matches(energy, zombie), "an abyssal zombie gives energy in the overworld");
            }
            pedestal.setEnergy(RendingPedestalBlockEntity.MAX_ENERGY);
            pedestal.setItem(RendingPedestalBlockEntity.SLOT_STAFF, new ItemStack(RitualItems.STAFF_OF_RENDING.get()));
            float health = shadow.getHealth();
            pedestal.serverTick();
            require(shadow.getHealth() < health && zombie.getHealth() == zombie.getMaxHealth(),
                "the rending pedestal hurts the wrong creatures");
            require(pedestal.stored("shadow") > 0 && pedestal.stored().size() == 1
                && pedestal.getContainedEnergy() == RendingPedestalBlockEntity.MAX_ENERGY - shadow.getMaxHealth() / 2.0F,
                "the rending pedestal keeps the wrong energy");
            System.out.println("RR_RENDING_OK energies=" + RendingRecipe.all(level).size());
        } finally {
            shadow.discard();
            zombie.discard();
            pedestal.clearContent();
        }
    }

    /** Fills a stand by shift-click, which passes its potions through a second stand into a chest. */
    private static void brew(ServerLevel level, BlockPos pos) {
        List<Item> bottles = List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);
        for (PotionBrewingCompat.Mix mix : ACEffects.BREWING) {
            ItemStack ingredient = new ItemStack(BuiltInRegistries.ITEM.get(ACRef.parse(mix.ingredient())));
            for (Item bottle : bottles) {
                ItemStack made = PotionBrewingCompat.mix(level, ingredient, PotionBrewingCompat.bottle(bottle, mix.from()));
                require(ItemStack.matches(made, PotionBrewingCompat.bottle(bottle, mix.to())), mix + " makes " + made);
            }
        }

        BlockState stand = BrewingStands.BREWING_STAND.get().defaultBlockState().setValue(BrewingStandBlock.FACING, Direction.EAST);
        level.setBlockAndUpdate(pos, stand);
        level.setBlockAndUpdate(pos.east(), stand);
        level.setBlockAndUpdate(pos.east(2), Blocks.CHEST.defaultBlockState());
        BrewingStandBlockEntity first = (BrewingStandBlockEntity) level.getBlockEntity(pos);
        BrewingStandBlockEntity second = (BrewingStandBlockEntity) level.getBlockEntity(pos.east());
        Container chest = (Container) level.getBlockEntity(pos.east(2));
        ServerLevelData data = (ServerLevelData) level.getLevelData();
        long time = data.getGameTime();
        try {
            ServerPlayer player = PlayerDevCompat.player(level);
            List<ItemStack> given = new ArrayList<>(List.of(new ItemStack(Items.BLAZE_POWDER, 2),
                new ItemStack(FoodItems.CORALIUM_PLAGUED_FLESH.get())));
            bottles.forEach(bottle -> given.add(PotionBrewingCompat.bottle(bottle, "minecraft:awkward")));
            AbstractContainerMenu menu = first.createMenu(1, player.getInventory(), player);
            for (int item = 0; item < given.size(); item++) {
                player.getInventory().setItem(9 + item, given.get(item).copy());
                menu.quickMoveStack(player, BrewingStandBlockEntity.SLOT_COUNT + item);
            }
            require(first.getItem(BrewingStandBlockEntity.SLOT_FUEL).getCount() == 2 && player.getInventory().isEmpty(),
                "a shift-click fills the brewing stand wrongly");
            second.setItem(BrewingStandBlockEntity.SLOT_FUEL, new ItemStack(Items.BLAZE_POWDER));
            second.setItem(BrewingStandBlockEntity.SLOT_INGREDIENT, new ItemStack(Items.REDSTONE));
            for (int tick = 0; tick < 850; tick++) {
                data.setGameTime(tick);
                first.serverTick();
                second.serverTick();
            }
            for (int slot = 0; slot < bottles.size(); slot++) {
                require(ItemStack.matches(chest.getItem(slot), PotionBrewingCompat.bottle(bottles.get(slot), "abyssalcraft:cplague_long")),
                    "the stands brewed " + chest.getItem(slot));
            }
            require(first.getItem(BrewingStandBlockEntity.SLOT_FUEL).getCount() == 1 && second.isEmpty(), "the stands kept something");
            System.out.println("RR_BREWING_OK recipes=" + ACEffects.BREWING.size());
        } finally {
            data.setGameTime(time);
            for (Container container : List.of(first, second, chest)) container.clearContent();
            level.removeBlock(pos.east(), false);
            level.removeBlock(pos.east(2), false);
        }
    }

    /** Every block with a menu opens it, whatever the player holds. */
    private static void clickBlocks(ServerLevel level, BlockPos pos) {
        ServerPlayer player = PlayerDevCompat.player(level);
        ItemStack stick = new ItemStack(Items.STICK);
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);
        int menus = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof EntityBlock) || !BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(ModInfo.MOD_ID)) continue;
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            if (!(level.getBlockEntity(pos) instanceof MenuProvider)) continue;
            require(player.gameMode.useItemOn(player, level, stick, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)).consumesAction(), block + " stays closed");
            menus++;
        }
        player.closeContainer();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        require(menus >= Machines.ALL.size() + 8, "only " + menus + " blocks have a menu");
        System.out.println("RR_MENUS_OK " + menus);
    }

    /** Every block with an inventory drops what lies in it. */
    private static void breakBlocks(ServerLevel level, BlockPos pos) {
        Item content = BuiltInRegistries.ITEM.get(ACRef.id("crystalbag_small"));
        int inventories = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof EntityBlock) || !BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(ModInfo.MOD_ID)) continue;
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            if (!(level.getBlockEntity(pos) instanceof Container inventory)) continue;
            inventory.setItem(0, new ItemStack(content));
            level.removeBlock(pos, false);
            List<ItemEntity> dropped = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0D), item -> item.getItem().is(content));
            require(dropped.size() == 1, block + " drops " + dropped.size() + " of its items");
            dropped.forEach(ItemEntity::discard);
            inventories++;
        }
        require(inventories >= Machines.ALL.size() + 8, "only " + inventories + " blocks have an inventory");
        System.out.println("RR_INVENTORIES_OK " + inventories);
    }

    private static LivingEntity creature(ServerLevel level, BlockPos pos, EntityType<? extends LivingEntity> type) {
        LivingEntity creature = MobSpawnCompat.create(type, level);
        creature.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        level.addFreshEntity(creature);
        return creature;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_MACHINE_FAIL " + message);
    }
}
